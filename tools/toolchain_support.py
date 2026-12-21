# Zhihu++ - Free & Ad-Free Zhihu client for all platforms.
# Copyright (C) 2024-2026, zly2006 <i@zly2006.me>
#
# This program is free software: you can redistribute it and/or modify
# it under the terms of the GNU Affero General Public License as published by
# the Free Software Foundation (version 3 only).
#
# This program is distributed in the hope that it will be useful,
# but WITHOUT ANY WARRANTY; without even the implied warranty of
# MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
# GNU Affero General Public License for more details.
#
# You should have received a copy of the GNU Affero General Public License
# along with this program. If not, see <https://www.gnu.org/licenses/>.

"""Toolchain 依赖图与 Maven 缓存解析共用的轻量工具。"""

from __future__ import annotations

import os
import re
from pathlib import Path

TREE_PREFIX = " │├╰─\t"
DEPENDENCY_MARKERS = (re.compile(r"\s+\(\*\)$"), re.compile(r"\s+\(c\)$"))


def default_m2_cache() -> Path:
    shared = os.environ.get("KOTLIN_CLI_SHARED_CACHE_DIR") or os.environ.get("KOTLIN_SHARED_CACHE_DIR")
    if shared:
        path = Path(shared).expanduser()
        return path if path.name == ".m2.cache" else path / ".m2.cache"
    cache_root = os.environ.get("XDG_CACHE_HOME")
    base = Path(cache_root).expanduser() if cache_root else Path.home() / ".cache"
    return base / "JetBrains" / "Kotlin" / ".m2.cache"


def version_key(name: str) -> tuple[int, ...]:
    return tuple(int(part) for part in re.findall(r"\d+", name))


def parse_dependency_graph(text: str) -> list[tuple[str, str, str]]:
    """Extract first-seen Maven coordinates from `kotlin show dependencies` output.

    Handles tree prefixes, `(*)` repeated markers, `(c)` constraint markers and
    `old -> resolved` version rewrites. Non-Maven and local module lines are
    skipped. A later non-constraint edge replaces the version of an earlier
    constraint-only edge while keeping the first-seen position.
    """
    order: list[str] = []
    resolved: dict[str, tuple[str, str, str, bool]] = {}
    for line in text.splitlines():
        stripped = line.strip(TREE_PREFIX)
        if not stripped or stripped.startswith(("Module ", "- ", "Dependencies ")):
            continue
        constraint = stripped.endswith("(c)")
        for pattern in DEPENDENCY_MARKERS:
            stripped = pattern.sub("", stripped)
        if " -> " in stripped:
            coordinate, final_version = stripped.rsplit(" -> ", 1)
            version_override = final_version.split(",", 1)[0].strip()
        else:
            coordinate = stripped
            version_override = None
        # Toolchain appends implicit-dependency annotations after a comma.
        coordinate = coordinate.split(",", 1)[0]
        parts = coordinate.split(":")
        if len(parts) not in (3, 5):
            continue
        group, artifact, version = parts[-3], parts[-2], parts[-1]
        if version_override:
            version = version_override
        if not group or not artifact or not version or any(" " in part for part in (group, artifact, version)):
            continue
        unique_id = f"{group}:{artifact}"
        if unique_id not in resolved:
            order.append(unique_id)
            resolved[unique_id] = (group, artifact, version, constraint)
        elif not constraint and (resolved[unique_id][3] or resolved[unique_id][2] == "unspecified"):
            previous = resolved[unique_id]
            resolved[unique_id] = (previous[0], previous[1], version, False)
    return [(resolved[unique_id][0], resolved[unique_id][1], resolved[unique_id][2]) for unique_id in order]
