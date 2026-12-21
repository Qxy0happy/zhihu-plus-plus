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
# MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
# GNU Affero General Public License for more details.
#
# You should have received a copy of the GNU Affero General Public License
# along with this program. If not, see <https://www.gnu.org/licenses/>.

"""Generate the Android AboutLibraries manifest without Gradle.

The dependency graph comes from `kotlin show dependencies`, Maven metadata from
the Toolchain Maven cache (with an optional Gradle cache fallback for local
compatibility), and the Full native notices from `android_full_licenses.py`.
"""

import argparse
import json
import os
import re
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ElementTree
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[1]
DEFAULT_OUTPUT = REPO_ROOT / "app/assets/aboutlibraries.json"
SPDX_DIR = REPO_ROOT / "app/tools/spdx"
NATIVE_SCRIPT = REPO_ROOT / "app/tools/android_full_licenses.py"
DEFAULT_GRADLE_CACHE = Path.home() / ".gradle/caches/modules-2/files-2.1"
SKIPPED_UNIQUE_IDS = {
    "com.mikepenz:aboutlibraries",
    "com.mikepenz:aboutlibraries-definitions",
}
SPDX_LICENSES = {
    "Apache-2.0": (
        "Apache License 2.0",
        "https://spdx.org/licenses/Apache-2.0.html",
    ),
    "MIT": (
        "MIT License",
        "https://spdx.org/licenses/MIT.html",
    ),
}
PLACEHOLDER = re.compile(r"\$\{([^{}]+)\}")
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


def local_name(tag: str) -> str:
    return tag.rsplit("}", 1)[-1]


def child_element(element: ElementTree.Element, name: str) -> ElementTree.Element | None:
    for child in element:
        if local_name(child.tag) == name:
            return child
    return None


def child_elements(element: ElementTree.Element, name: str) -> list[ElementTree.Element]:
    return [child for child in element if local_name(child.tag) == name]


def element_text(element: ElementTree.Element | None) -> str | None:
    if element is None:
        return None
    text = "".join(element.itertext()).strip()
    return text or None


def child_text(element: ElementTree.Element, name: str) -> str | None:
    return element_text(child_element(element, name))

def element_attribute(element: ElementTree.Element, name: str) -> str | None:
    for key, value in element.attrib.items():
        if local_name(key) == name or key == name:
            return value
    return None


def append_attr(element: ElementTree.Element, name: str) -> bool | None:
    value = element_attribute(element, name)
    if value is None:
        return None
    return value.strip().lower() != "false"


def extrapolate_url(parent_url: str, child_directory: str, path_adjustment: str) -> str:
    url = parent_url
    for part in (path_adjustment, child_directory):
        if not part:
            continue
        initial_ends_with_slash = url.endswith("/")
        part_starts_with_slash = part.startswith("/")
        if part_starts_with_slash:
            if initial_ends_with_slash:
                url = url[:-1]
        elif not initial_ends_with_slash:
            url += "/"
        url += part
        if initial_ends_with_slash and not part.endswith("/"):
            url += "/"
    return url


def child_path_adjustment(parent_modules: list[str], child_name: str, child_directory: str) -> str:
    for module in parent_modules:
        module = module.replace("\\", "/")
        if module.lower().endswith(".xml"):
            module = module[:module.rfind("/") + 1]
        module_name = module[:-1] if module.endswith("/") else module
        last_slash = module_name.rfind("/")
        module_name = module_name[last_slash + 1:]
        if (module_name == child_name or module_name == child_directory) and last_slash >= 0:
            return module[:last_slash]
    return ""



def parse_raw_pom(path: Path) -> dict:
    try:
        root = ElementTree.parse(path).getroot()
    except ElementTree.ParseError as error:
        raise ValueError(f"无法解析 POM {path}: {error}") from error
    parent_element = child_element(root, "parent")
    parent = None
    if parent_element is not None:
        parent_group = child_text(parent_element, "groupId")
        parent_artifact = child_text(parent_element, "artifactId")
        parent_version = child_text(parent_element, "version")
        if parent_group and parent_artifact and parent_version:
            parent = (parent_group, parent_artifact, parent_version)
    properties = {}
    properties_element = child_element(root, "properties")
    if properties_element is not None:
        for property_element in properties_element:
            properties[local_name(property_element.tag)] = element_text(property_element) or ""
    organization = None
    organization_element = child_element(root, "organization")
    if organization_element is not None:
        organization = {
            "name": child_text(organization_element, "name"),
            "url": child_text(organization_element, "url"),
        }
    licenses = []
    licenses_element = child_element(root, "licenses")
    if licenses_element is not None:
        for license_element in child_elements(licenses_element, "license"):
            licenses.append((child_text(license_element, "name") or "", child_text(license_element, "url")))
    developers = []
    developers_element = child_element(root, "developers")
    if developers_element is not None:
        for developer_element in child_elements(developers_element, "developer"):
            name = child_text(developer_element, "name")
            organization_url = (
                child_text(developer_element, "organizationUrl")
                or child_text(developer_element, "organisationUrl")
            )
            developers.append((name, organization_url))
    scm = None
    scm_element = child_element(root, "scm")
    if scm_element is not None:
        scm = {
            "connection": child_text(scm_element, "connection"),
            "developerConnection": child_text(scm_element, "developerConnection"),
            "url": child_text(scm_element, "url"),
        }
    modules = []
    modules_element = child_element(root, "modules")
    if modules_element is not None:
        for module_element in child_elements(modules_element, "module"):
            text = element_text(module_element)
            if text:
                modules.append(text)
    scm_flags = None
    if scm_element is not None:
        scm_flags = {
            "connection": append_attr(scm_element, "child.scm.connection.inherit.append.path"),
            "developerConnection": append_attr(
                scm_element, "child.scm.developerConnection.inherit.append.path"
            ),
            "url": append_attr(scm_element, "child.scm.url.inherit.append.path"),
        }
    return {
        "parent": parent,
        "groupId": child_text(root, "groupId"),
        "artifactId": child_text(root, "artifactId"),
        "version": child_text(root, "version"),
        "packaging": child_text(root, "packaging"),
        "name": child_text(root, "name"),
        "description": child_text(root, "description"),
        "url": child_text(root, "url"),
        "properties": properties,
        "organization": organization,
        "licenses": licenses,
        "developers": developers,
        "scm": scm,
        "modules": modules,
        "url_append": append_attr(root, "child.project.url.inherit.append.path"),
        "scm_flags": scm_flags,
    }


class PropertyResolver:
    def __init__(self, properties: dict[str, str], builtins: dict[str, str]):
        self.values = dict(properties)
        self.values.update(builtins)
        self.cache: dict[str, str] = {}
        self.resolving: set[str] = set()

    def resolve(self, text: str | None) -> str | None:
        if text is None:
            return None
        result = text
        for _ in range(16):
            resolved = PLACEHOLDER.sub(self._replace, result)
            if resolved == result:
                return resolved
            result = resolved
        return result

    def _replace(self, match: re.Match[str]) -> str:
        key = match.group(1)
        if key in self.cache:
            return self.cache[key]
        if key in self.values:
            if key in self.resolving:
                return match.group(0)
            self.resolving.add(key)
            value = self.resolve(self.values[key]) or ""
            self.resolving.discard(key)
            self.cache[key] = value
            return value
        if key.startswith("env."):
            return os.environ.get(key[4:], match.group(0))
        return match.group(0)


def clean_value(value: str | None) -> str | None:
    if value is None:
        return None
    value = value.strip()
    return value or None


class PomResolver:
    def __init__(self, m2_cache: Path, fallback_gradle_cache: bool):
        self.m2_cache = m2_cache
        self.fallback_gradle_cache = fallback_gradle_cache
        self.raw_cache: dict[Path, dict] = {}
        self.effective_cache: dict[tuple[str, str, str], dict | None] = {}
        self.loading: set[tuple[str, str, str]] = set()
        self.warned: set[str] = set()

    def warn(self, message: str) -> None:
        if message not in self.warned:
            self.warned.add(message)
            print(f"warning: {message}", file=sys.stderr)

    def find_pom(self, group: str, artifact: str, version: str) -> Path | None:
        toolchain_path = (
            self.m2_cache / group.replace(".", "/") / artifact / version / f"{artifact}-{version}.pom"
        )
        if toolchain_path.is_file():
            return toolchain_path
        if self.fallback_gradle_cache:
            version_dir = DEFAULT_GRADLE_CACHE / group / artifact / version
            matches = sorted(version_dir.glob(f"*/{artifact}-{version}.pom"))
            if matches:
                return matches[0]
        return None

    def raw_pom(self, path: Path) -> dict:
        if path not in self.raw_cache:
            self.raw_cache[path] = parse_raw_pom(path)
        return self.raw_cache[path]

    def load(self, group: str, artifact: str, version: str) -> dict | None:
        key = (group, artifact, version)
        if key in self.effective_cache:
            return self.effective_cache[key]
        if key in self.loading:
            raise ValueError(f"POM parent 循环引用: {group}:{artifact}:{version}")
        path = self.find_pom(group, artifact, version)
        if path is None:
            self.effective_cache[key] = None
            return None
        self.loading.add(key)
        try:
            effective = self._effective(key, path)
        finally:
            self.loading.discard(key)
        self.effective_cache[key] = effective
        return effective

    def _effective(self, coordinate: tuple[str, str, str], path: Path) -> dict:
        group, artifact, version = coordinate
        raw = self.raw_pom(path)
        parent_effective = None
        if raw["parent"] is not None:
            parent_group, parent_artifact, parent_version = raw["parent"]
            parent_effective = self.load(parent_group, parent_artifact, parent_version)
            if parent_effective is None:
                self.warn(
                    f"未找到父 POM {parent_group}:{parent_artifact}:{parent_version}"
                    f"（{group}:{artifact}:{version}）"
                )
        effective_group = raw["groupId"] or (
            parent_effective["groupId"] if parent_effective else
            raw["parent"][0] if raw["parent"] else group
        )
        effective_artifact = raw["artifactId"] or artifact
        effective_version = raw["version"] or (
            parent_effective["version"] if parent_effective else
            raw["parent"][2] if raw["parent"] else version
        )
        properties = dict(parent_effective["properties"]) if parent_effective else {}
        properties.update(raw["properties"])
        builtins = {
            "project.groupId": effective_group,
            "pom.groupId": effective_group,
            "project.artifactId": effective_artifact,
            "pom.artifactId": effective_artifact,
            "project.version": effective_version,
            "pom.version": effective_version,
            "project.packaging": raw["packaging"] or "jar",
        }
        if raw["parent"] is not None:
            parent_group, parent_artifact, parent_version = raw["parent"]
            builtins.update({
                "project.parent.groupId": parent_group,
                "pom.parent.groupId": parent_group,
                "project.parent.artifactId": parent_artifact,
                "pom.parent.artifactId": parent_artifact,
                "project.parent.version": parent_version,
                "pom.parent.version": parent_version,
            })
        resolver = PropertyResolver(properties, builtins)
        effective_group = clean_value(resolver.resolve(effective_group)) or group
        effective_artifact = clean_value(resolver.resolve(effective_artifact)) or artifact
        effective_version = clean_value(resolver.resolve(effective_version)) or version


        def resolve_optional(value: str | None) -> str | None:
            return clean_value(resolver.resolve(value)) if value is not None else None

        def pick_string(own: str | None, inherited: str | None) -> str | None:
            if own is not None:
                resolved = resolve_optional(own)
                if resolved is not None:
                    return resolved
            return inherited

        def resolve_dict(own: dict | None, inherited: dict | None, keys: tuple[str, ...]) -> dict | None:
            if own is not None:
                return {key: resolve_optional(own.get(key)) for key in keys}
            return dict(inherited) if inherited is not None else None

        organization = resolve_dict(raw["organization"], parent_effective["organization"] if parent_effective else None,
                                    ("name", "url"))
        child_directory = raw["properties"].get("project.directory") or effective_artifact
        parent_modules = parent_effective["modules"] if parent_effective else []
        adjustment = child_path_adjustment(parent_modules, effective_artifact, child_directory)
        if raw["url"] is not None:
            url = resolve_optional(raw["url"])
        else:
            url = None
        if url is None and parent_effective is not None:
            parent_url = parent_effective["url"]
            if parent_url is not None:
                url = (
                    extrapolate_url(parent_url, child_directory, adjustment)
                    if parent_effective["url_append"] else parent_url
                )
        parent_scm = parent_effective["scm"] if parent_effective else None
        parent_scm_append = parent_effective["scm_append"] if parent_effective else None
        own_scm = raw["scm"]
        scm = None
        if own_scm is not None or parent_scm is not None:
            scm = {}
            for key in ("connection", "developerConnection", "url"):
                own_value = resolve_optional(own_scm.get(key)) if own_scm is not None else None
                if own_value is not None:
                    scm[key] = own_value
                    continue
                inherited_value = parent_scm.get(key) if parent_scm is not None else None
                if inherited_value is not None:
                    append = parent_scm_append.get(key, True) if parent_scm_append is not None else True
                    scm[key] = (
                        extrapolate_url(inherited_value, child_directory, adjustment)
                        if append else inherited_value
                    )
                else:
                    scm[key] = None
        scm_append = {}
        for key in ("connection", "developerConnection", "url"):
            own_flag = raw["scm_flags"].get(key) if raw["scm_flags"] is not None else None
            inherited_flag = (
                parent_scm_append.get(key) if parent_scm_append is not None else None
            )
            if own_flag is not None:
                scm_append[key] = own_flag
            elif inherited_flag is not None:
                scm_append[key] = inherited_flag
            else:
                scm_append[key] = True
        if raw["licenses"]:
            licenses = [(resolver.resolve(name) or "", resolve_optional(url)) for name, url in raw["licenses"]]
        else:
            licenses = list(parent_effective["licenses"]) if parent_effective else []
        if raw["developers"]:
            developers = [
                (resolve_optional(name), resolve_optional(organization_url))
                for name, organization_url in raw["developers"]
            ]
        else:
            developers = list(parent_effective["developers"]) if parent_effective else []
        url_append = raw["url_append"]
        if url_append is None:
            url_append = parent_effective["url_append"] if parent_effective else True
        return {
            "groupId": effective_group,
            "artifactId": effective_artifact,
            "version": effective_version,
            "name": pick_string(raw["name"], parent_effective["name"] if parent_effective else None),
            "description": pick_string(
                raw["description"], parent_effective["description"] if parent_effective else None
            ),
            "url": url,
            "url_append": url_append,
            "modules": raw["modules"],
            "properties": properties,
            "organization": organization,
            "licenses": licenses,
            "developers": developers,
            "scm": scm,
            "scm_append": scm_append,
        }


def fix_library_name(unique_id: str, value: str) -> str:
    if value.startswith("Android Support Library"):
        value = value.replace("Android Support Library", "Support")
    elif value.startswith("Android Support"):
        value = value.replace("Android Support", "Support")
    elif value.startswith("org.jetbrains.kotlin:"):
        value = value.replace("org.jetbrains.kotlin:", "")
    elif value == "${project.groupId}:${project.artifactId}":
        value = unique_id
    return value.strip()


def map_license(name: str, url: str | None) -> str | None:
    lowered = name.lower()
    if "apache" in lowered or (url is not None and url.lower().endswith("license-2.0.txt")):
        return "Apache-2.0"
    if "mit" in lowered:
        return "MIT"
    return None


def read_spdx_content(license_id: str) -> str:
    path = SPDX_DIR / f"{license_id}.txt"
    if not path.is_file():
        raise ValueError(f"缺少许可文本文件: {path}")
    return path.read_text(encoding="utf-8")


def build_library(effective: dict, resolved_version: str, warnings: set[str]) -> dict | None:
    unique_id = f"{effective['groupId']}:{effective['artifactId']}"
    if unique_id in SKIPPED_UNIQUE_IDS:
        return None
    raw_name = effective["name"] or unique_id
    name = fix_library_name(unique_id, raw_name)
    description = effective["description"] or ""
    if description == "null":
        description = ""
    version = effective["version"] or resolved_version
    library: dict = {
        "uniqueId": unique_id,
        "artifactVersion": version,
        "name": name,
        "description": description,
    }
    if effective["url"]:
        library["website"] = effective["url"]
    developers = []
    seen_developers = set()
    for developer_name, organization_url in effective["developers"]:
        key = (developer_name, organization_url)
        if key in seen_developers:
            continue
        seen_developers.add(key)
        developer = {}
        if developer_name:
            developer["name"] = developer_name
        if organization_url:
            developer["organisationUrl"] = organization_url
        developers.append(developer)
    library["developers"] = developers
    if effective["organization"] is not None:
        organization = {}
        if effective["organization"].get("name"):
            organization["name"] = effective["organization"]["name"]
        if effective["organization"].get("url"):
            organization["url"] = effective["organization"]["url"]
        library["organization"] = organization
    if effective["scm"] is not None:
        scm = {}
        for key in ("connection", "developerConnection", "url"):
            if effective["scm"].get(key):
                scm[key] = effective["scm"][key]
        library["scm"] = scm
    license_ids = []
    for raw_license_name, raw_license_url in effective["licenses"]:
        mapped = map_license(raw_license_name, raw_license_url)
        if mapped is None:
            fallback = raw_license_name.strip() or raw_license_url
            if not fallback:
                message = f"{unique_id}: 许可缺少名称与 URL，已跳过"
                if message not in warnings:
                    warnings.add(message)
                    print(f"warning: {message}", file=sys.stderr)
                continue
            message = f"{unique_id}: 无法将许可映射到 SPDX（name={raw_license_name!r}, url={raw_license_url!r}），保留原名称 {fallback!r}"
            if message not in warnings:
                warnings.add(message)
                print(f"warning: {message}", file=sys.stderr)
            license_id = fallback
        else:
            license_id = mapped
        if license_id not in license_ids:
            license_ids.append(license_id)
    library["licenses"] = license_ids
    library["funding"] = []
    return library


def build_spdx_license_entries(used_ids: set[str], warnings: set[str]) -> dict[str, dict]:
    entries = {}
    for license_id in sorted(used_ids):
        info = SPDX_LICENSES.get(license_id)
        if info is not None:
            name, url = info
            content = read_spdx_content(license_id)
            entries[license_id] = {
                "name": name,
                "url": url,
                "content": content,
                "internalHash": license_id,
                "spdxId": license_id,
                "hash": license_id,
            }
        else:
            content_path = SPDX_DIR / f"{license_id}.txt"
            content = content_path.read_text(encoding="utf-8") if content_path.is_file() else ""
            if not content:
                message = f"未找到未映射许可 {license_id!r} 的本地文本"
                if message not in warnings:
                    warnings.add(message)
                    print(f"warning: {message}", file=sys.stderr)
            entries[license_id] = {
                "name": license_id,
                "url": "",
                "content": content,
                "spdxId": None,
            }
    return entries


def generate_native_manifest() -> dict:
    with tempfile.TemporaryDirectory(prefix="android-full-licenses-") as temporary:
        output = Path(temporary) / "native.json"
        command = [
            sys.executable,
            "-I",
            str(NATIVE_SCRIPT),
            "--manifest",
            str(REPO_ROOT / "rs-hf-tokenizer/Cargo.toml"),
            "--sentence-license",
            str(REPO_ROOT / "sentence_embeddings/LICENSE"),
            "--license-supplements",
            str(REPO_ROOT / "app/third-party-licenses/android-full/sources.json"),
            "--target",
            "aarch64-linux-android",
            "--target",
            "x86_64-linux-android",
            "--output",
            str(output),
        ]
        result = subprocess.run(
            command,
            cwd=REPO_ROOT,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            encoding="utf-8",
        )
        if result.returncode != 0:
            raise ValueError(
                "生成 Full 原生许可清单失败（android_full_licenses.py 退出码 "
                f"{result.returncode}）:\n{result.stderr.strip()}"
            )
        return json.loads(output.read_text(encoding="utf-8"))


def load_native_manifest(path: Path) -> dict:
    try:
        manifest = json.loads(path.read_text(encoding="utf-8"))
    except OSError as error:
        raise ValueError(f"无法读取 native 许可清单 {path}: {error}") from error
    if not isinstance(manifest, dict) or not isinstance(manifest.get("libraries"), list) \
            or not isinstance(manifest.get("licenses"), dict):
        raise ValueError(f"native 许可清单格式不正确: {path}")
    return manifest


def merge_native_manifest(libraries: list[dict], licenses: dict[str, dict], native: dict) -> None:
    for license_id, license_entry in native["licenses"].items():
        content = license_entry.get("content")
        if not isinstance(content, str) or not content.strip():
            raise ValueError(f"native 许可缺少文本: {license_id}")
        if license_id in licenses and licenses[license_id] != license_entry:
            raise ValueError(f"许可标识冲突: {license_id}")
        licenses[license_id] = license_entry
    existing_ids = {library["uniqueId"] for library in libraries}
    for library in native["libraries"]:
        unique_id = library.get("uniqueId")
        if not isinstance(unique_id, str) or not unique_id.startswith("android-full:"):
            raise ValueError(f"native 库 uniqueId 无效: {unique_id!r}")
        if unique_id in existing_ids:
            raise ValueError(f"native 库重复: {unique_id}")
        license_ids = library.get("licenses")
        if not isinstance(license_ids, list) or not license_ids or any(
                license_id not in licenses for license_id in license_ids):
            raise ValueError(f"native 库缺少许可: {unique_id}")
        existing_ids.add(unique_id)
        libraries.append(library)


def filter_platform_variant_roots(libraries: list[dict]) -> list[dict]:
    """Drop `-android`/`-jvm` platform variants when their root library is present.

    Platform-only artifacts without a matching root (for example
    `onnxruntime-android`) are kept unchanged.
    """
    root_ids = {library["uniqueId"] for library in libraries}
    filtered: list[dict] = []
    for library in libraries:
        unique_id = library["uniqueId"]
        for suffix in ("-android", "-jvm"):
            if unique_id.endswith(suffix) and unique_id[: -len(suffix)] in root_ids:
                break
        else:
            filtered.append(library)
    return filtered


def generate_manifest(args: argparse.Namespace) -> str:
    if args.dependencies_stdin:
        dependency_text = sys.stdin.read()
    elif args.dependencies_file is not None:
        dependency_text = args.dependencies_file.read_text(encoding="utf-8")
    else:
        command = [
            str(REPO_ROOT / "kotlin"),
            "show",
            "dependencies",
            "-m",
            "app",
            "--exclude-tests",
        ]
        result = subprocess.run(
            command,
            cwd=REPO_ROOT,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            encoding="utf-8",
        )
        if result.returncode != 0:
            raise ValueError(
                f"读取 Toolchain 依赖图失败（退出码 {result.returncode}）:\n{result.stderr.strip()}"
            )
        dependency_text = result.stdout
    coordinates = parse_dependency_graph(dependency_text)
    m2_cache = args.m2_cache.expanduser() if args.m2_cache is not None else default_m2_cache()
    if not m2_cache.is_dir():
        raise ValueError(f"Toolchain Maven 缓存目录不存在: {m2_cache}")
    pom_resolver = PomResolver(m2_cache, args.fallback_gradle_cache)
    missing = [
        f"{group}:{artifact}:{version}"
        for group, artifact, version in coordinates
        if pom_resolver.find_pom(group, artifact, version) is None
    ]
    if missing:
        hint = "" if args.fallback_gradle_cache else "（可使用 --fallback-gradle-cache 回退到本地 Gradle 缓存）"
        raise ValueError("缺少以下坐标的 POM 文件" + hint + ":\n" + "\n".join(f"  {item}" for item in missing))
    warnings: set[str] = set()
    libraries_by_id: dict[str, dict] = {}
    for group, artifact, version in coordinates:
        effective = pom_resolver.load(group, artifact, version)
        if effective is None:
            continue
        library = build_library(effective, version, warnings)
        if library is None or library["uniqueId"] in libraries_by_id:
            continue
        libraries_by_id[library["uniqueId"]] = library
    libraries = filter_platform_variant_roots(list(libraries_by_id.values()))
    used_license_ids = {
        license_id for library in libraries for license_id in library["licenses"]
    }
    licenses = build_spdx_license_entries(used_license_ids, warnings)
    if args.native_manifest is not None:
        native = load_native_manifest(args.native_manifest)
    else:
        native = generate_native_manifest()
    merge_native_manifest(libraries, licenses, native)
    libraries.sort(key=lambda library: library["uniqueId"])
    sorted_licenses = {key: licenses[key] for key in sorted(licenses)}
    return json.dumps({"libraries": libraries, "licenses": sorted_licenses},
                      ensure_ascii=False, indent=2) + "\n"


def write_output(path: Path, content: str) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    mode = (path.stat().st_mode & 0o777) if path.exists() else 0o644
    temporary_path = None
    try:
        with tempfile.NamedTemporaryFile(
            mode="w", encoding="utf-8", newline="\n", dir=path.parent, delete=False,
        ) as output:
            temporary_path = Path(output.name)
            output.write(content)
            output.flush()
            os.fsync(output.fileno())
        os.chmod(temporary_path, mode)
        temporary_path.replace(path)
    finally:
        if temporary_path is not None:
            temporary_path.unlink(missing_ok=True)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, default=DEFAULT_OUTPUT,
                        help=f"输出清单路径（默认 {DEFAULT_OUTPUT}）")
    parser.add_argument("--m2-cache", type=Path,
                        help="Toolchain Maven 缓存目录（默认 ~/.cache/JetBrains/Kotlin/.m2.cache，"
                             "支持 KOTLIN_CLI_SHARED_CACHE_DIR/KOTLIN_SHARED_CACHE_DIR）")
    parser.add_argument("--fallback-gradle-cache", action="store_true",
                        help="缺少 Toolchain POM 时回退到 ~/.gradle/caches/modules-2/files-2.1（默认关闭）")
    dependencies_group = parser.add_mutually_exclusive_group()
    dependencies_group.add_argument("--dependencies-file", type=Path,
                                    help="从文件读取 `kotlin show dependencies` 输出，不执行 Toolchain")
    dependencies_group.add_argument("--dependencies-stdin", action="store_true",
                                    help="从标准输入读取 `kotlin show dependencies` 输出")
    parser.add_argument("--native-manifest", type=Path,
                        help="复用已有 android_full_licenses.py 输出的 native.json（离线/测试）")
    parser.add_argument("--check", action="store_true",
                        help="只比较生成结果与目标文件是否逐字节一致，不同则退出 1")
    args = parser.parse_args()
    try:
        content = generate_manifest(args)
        output = args.output
        if args.check:
            if not output.is_file():
                print(f"许可证清单不存在: {output}", file=sys.stderr)
                return 1
            if output.read_bytes() != content.encode("utf-8"):
                print(f"许可证清单与生成结果不一致: {output}", file=sys.stderr)
                return 1
            return 0
        write_output(output, content)
        return 0
    except (OSError, ValueError) as error:
        print(f"生成 Android 许可证清单失败: {error}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    sys.exit(main())
