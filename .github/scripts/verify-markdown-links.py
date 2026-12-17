#!/usr/bin/env python3
# Zhihu++ - Free & Ad-Free Zhihu client for all platforms.
# Copyright (C) 2024-2026, zly2006 <i@zly2006.me>
#
# This program is free software: you can redistribute it and/or modify
# it under the terms of the GNU Affero General Public License as published by
# the Free Software Foundation (version 3 only).
#
# This program is distributed in the hope that it will be useful,
# but WITHOUT ANY WARRANTY; without even the implied warranty of
# MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
# GNU Affero General Public License for more details.
#
# You should have received a copy of the GNU Affero General Public License
# along with this program.  If not, see <https://www.gnu.org/licenses/>.
"""校验仓库 Markdown 相对链接以及 CLAUDE.md 指向的 agent 文档。"""

import re
import sys
from pathlib import Path
from urllib.parse import unquote

ROOT = Path(__file__).resolve().parents[2]
EXCLUDED_DIRS = {
    ".agents",
    ".claude",
    ".git",
    ".gradle",
    ".idea",
    ".jj",
    ".kotlin",
    ".worktrees",
    "build",
    "node_modules",
    "target",
}
SCHEME_RE = re.compile(r"^[A-Za-z][A-Za-z0-9+.-]*:")
AGENT_DOC_RE = re.compile(r"docs/agents/[A-Za-z0-9._/-]+\.md")
REFERENCE_RE = re.compile(r"^\s*\[[^\]]+\]:\s*(?:<([^>\n]+)>|(\S+))")
FENCE_RE = re.compile(r"(`{3,}|~{3,})")


def markdown_files():
    for path in sorted(ROOT.rglob("*.md")):
        relative_parts = path.relative_to(ROOT).parts
        if any(part in EXCLUDED_DIRS for part in relative_parts):
            continue
        if path.is_symlink():
            continue
        yield path


def strip_code_spans(line):
    result = []
    index = 0
    while index < len(line):
        if line[index] == "`":
            end_of_ticks = index
            while end_of_ticks < len(line) and line[end_of_ticks] == "`":
                end_of_ticks += 1
            ticks = line[index:end_of_ticks]
            end = line.find(ticks, end_of_ticks)
            if end != -1:
                result.append(" ")
                index = end + len(ticks)
                continue
        result.append(line[index])
        index += 1
    return "".join(result)


def destinations(line):
    position = 0
    while True:
        start = line.find("](", position)
        if start == -1:
            return
        index = start + 2
        depth = 1
        while index < len(line) and depth:
            if line[index] == "\\":
                index += 2
                continue
            if line[index] == "(":
                depth += 1
            elif line[index] == ")":
                depth -= 1
            index += 1
        if depth:
            return
        raw = line[start + 2 : index - 1].strip()
        if raw.startswith("<"):
            end = raw.find(">")
            if end != -1:
                yield raw[1:end]
        else:
            token = raw.split(None, 1)
            if token:
                yield token[0]
        position = index


def targets(path):
    fenced = False
    fence_char = ""
    fence_length = 0
    for lineno, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
        match = FENCE_RE.match(line.lstrip())
        if match:
            token = match.group(1)
            if not fenced:
                fenced = True
                fence_char = token[0]
                fence_length = len(token)
            elif token[0] == fence_char and len(token) >= fence_length:
                fenced = False
            continue
        if fenced:
            continue
        cleaned = strip_code_spans(line)
        for target in destinations(cleaned):
            yield lineno, target
        reference = REFERENCE_RE.match(cleaned)
        if reference:
            yield lineno, reference.group(1) or reference.group(2)


def relative_target(target):
    target = target.strip()
    if not target or target.startswith(("#", "//")) or SCHEME_RE.match(target):
        return None
    path = target.split("#", 1)[0].split("?", 1)[0]
    path = unquote(path)
    if not path or path.startswith("/"):
        return None
    return path


def main():
    errors = []
    files = list(markdown_files())
    for path in files:
        relative_path = path.relative_to(ROOT)
        for lineno, target in targets(path):
            local = relative_target(target)
            if local is None:
                continue
            resolved = (path.parent / local).resolve()
            try:
                resolved.relative_to(ROOT)
            except ValueError:
                errors.append(f"{relative_path}:{lineno}: link escapes repository: {target}")
                continue
            if not resolved.exists():
                errors.append(f"{relative_path}:{lineno}: missing link target: {target}")

    claude = ROOT / "CLAUDE.md"
    if claude.is_file():
        for lineno, line in enumerate(claude.read_text(encoding="utf-8").splitlines(), 1):
            for reference in sorted(set(AGENT_DOC_RE.findall(line))):
                if not (ROOT / reference).is_file():
                    errors.append(f"CLAUDE.md:{lineno}: missing agent doc: {reference}")

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        print(f"Found {len(errors)} broken documentation reference(s).", file=sys.stderr)
        return 1
    print(f"Documentation references are valid ({len(files)} Markdown files).")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
