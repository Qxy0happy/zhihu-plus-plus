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

"""Build, install and run the HFTokenizer Android instrumentation test with Android SDK build tools."""

from __future__ import annotations

import argparse
import hashlib
import os
import re
import shutil
import subprocess
import sys
from io import BytesIO
from pathlib import Path
from typing import Any
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen
from xml.etree import ElementTree as ET
from zipfile import BadZipFile, ZipFile

sys.path.insert(0, str(Path(__file__).resolve().parent))
from toolchain_support import default_m2_cache, parse_dependency_graph, version_key

DEFAULT_ROOT = Path(__file__).resolve().parents[1]
TEST_SOURCE_RELATIVE = Path(
    "sentence_embeddings/androidTest/java/com/ml/shubham0204/sentence_embeddings/HFTokenizerInstrumentedTest.java"
)
TEST_PACKAGE = "com.github.zly2006.zhplus.test"
TARGET_PACKAGE = "com.github.zly2006.zhplus"
RUNNER = "androidx.test.runner.AndroidJUnitRunner"
TEST_CLASS = "com.ml.shubham0204.sentence_embeddings.HFTokenizerInstrumentedTest"
EXPECTED_TEST_COUNT = 4

# Test runtime closure resolved from `./kotlin show dependencies -m sentence_embeddings
# --include-tests --scope runtime`; versions are required to match the Toolchain graph.
REQUIRED_DEPENDENCIES = (
    ("androidx.test.ext", "junit", "aar"),
    ("androidx.test", "runner", "aar"),
    ("androidx.test", "monitor", "aar"),
    ("androidx.test.services", "storage", "aar"),
    ("androidx.tracing", "tracing", "aar"),
    ("androidx.annotation", "annotation", "jar"),
    ("junit", "junit", "jar"),
    ("org.hamcrest", "hamcrest-core", "jar"),
    ("org.jetbrains.kotlin", "kotlin-stdlib", "jar"),
)

MAVEN_REPOSITORIES = (
    "https://dl.google.com/dl/android/maven2",
    "https://repo1.maven.org/maven2",
)


class BuildError(RuntimeError):
    pass


def redacted(command: list[Any]) -> str:
    parts = []
    redact_next = False
    for part in command:
        text = str(part)
        if redact_next:
            text = "***"
            redact_next = False
        elif text in ("--ks-pass", "--key-pass", "-storepass", "-keypass"):
            redact_next = True
        parts.append(text)
    return " ".join(parts)


def run_command(command: list[Any], *, cwd: Path | None = None, check: bool = True) -> subprocess.CompletedProcess[str]:
    display = redacted(command)
    print(f"$ {display}", flush=True)
    try:
        process = subprocess.run(
            [str(part) for part in command],
            cwd=str(cwd) if cwd else None,
            text=True,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            check=False,
        )
    except OSError as error:
        raise BuildError(f"Failed to start {display}: {error}") from error
    if process.stdout:
        print(process.stdout, end="" if process.stdout.endswith("\n") else "\n", flush=True)
    if check and process.returncode != 0:
        raise BuildError(f"Command failed with exit code {process.returncode}: {display}")
    return process


def find_jdk_tool(name: str) -> str:
    candidates: list[Path] = []
    java_home = os.environ.get("JAVA_HOME")
    if java_home:
        candidates.append(Path(java_home) / "bin" / name)
        if os.name == "nt":
            candidates.append(Path(java_home) / "bin" / f"{name}.exe")
    found = shutil.which(name)
    if found:
        candidates.append(Path(found))
    for candidate in candidates:
        if candidate.is_file():
            return str(candidate)
    raise BuildError(f"JDK tool not found: {name} (set JAVA_HOME or PATH)")


def resolve_sdk(args: argparse.Namespace) -> Path:
    sdk = args.android_home or os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    if not sdk:
        raise BuildError("Android SDK not found: set ANDROID_HOME or pass --android-home")
    path = Path(sdk).expanduser().resolve()
    if not path.is_dir():
        raise BuildError(f"Android SDK directory does not exist: {path}")
    return path


def resolve_build_tools(sdk: Path, explicit: str | None) -> Path:
    required = ("aapt2", "d8", "zipalign", "apksigner")
    if explicit:
        candidate = Path(explicit).expanduser()
        if not candidate.is_dir():
            candidate = sdk / "build-tools" / explicit
        if not candidate.is_dir():
            raise BuildError(f"Android build-tools directory does not exist: {explicit}")
        missing = [tool for tool in required if not (candidate / tool).is_file()]
        if missing:
            raise BuildError(f"Build-tools {candidate} is missing: {', '.join(missing)}")
        return candidate.resolve()
    root = sdk / "build-tools"
    if not root.is_dir():
        raise BuildError(f"Android build-tools directory not found: {root}")
    versions = sorted(
        (entry for entry in root.iterdir() if entry.is_dir()),
        key=lambda entry: version_key(entry.name),
        reverse=True,
    )
    for candidate in versions:
        if all((candidate / tool).is_file() for tool in required):
            return candidate.resolve()
    raise BuildError(f"No complete Android build-tools found in {root}")


def resolve_platform_jar(sdk: Path, explicit: str | None) -> Path:
    if explicit:
        path = Path(explicit).expanduser().resolve()
        if not path.is_file():
            raise BuildError(f"Android platform jar does not exist: {path}")
        return path
    root = sdk / "platforms"
    if not root.is_dir():
        raise BuildError(f"Android platforms directory not found: {root}")
    candidates = sorted(
        (entry / "android.jar" for entry in root.iterdir() if (entry / "android.jar").is_file()),
        key=lambda path: version_key(path.parent.name),
        reverse=True,
    )
    if not candidates:
        raise BuildError(f"No platforms/*/android.jar found in {root}")
    return candidates[0].resolve()


def resolve_adb(sdk: Path) -> Path:
    candidate = sdk / "platform-tools" / "adb"
    if candidate.is_file():
        return candidate.resolve()
    found = shutil.which("adb")
    if found:
        return Path(found)
    raise BuildError("adb not found: install Android SDK platform-tools or add adb to PATH")


def read_yaml_scalar(text: str, key: str, source: Path) -> str:
    match = re.search(rf"^\s*{re.escape(key)}:\s*([^\s#]+)\s*$", text, re.MULTILINE)
    if not match:
        raise BuildError(f"Missing {key} in {source}")
    return match.group(1)


def read_app_config(root: Path) -> dict[str, Any]:
    module_yaml = root / "app" / "module.yaml"
    if not module_yaml.is_file():
        raise BuildError(f"Missing {module_yaml}")
    text = module_yaml.read_text(encoding="utf-8")
    application_id = read_yaml_scalar(text, "applicationId", module_yaml)
    if application_id != TARGET_PACKAGE:
        raise BuildError(f"Unexpected applicationId in {module_yaml}: {application_id} != {TARGET_PACKAGE}")
    min_sdk = int(read_yaml_scalar(text, "minSdk", module_yaml))
    if min_sdk != 27:
        raise BuildError(f"Unexpected minSdk in {module_yaml}: {min_sdk} != 27")
    target_sdk = int(read_yaml_scalar(text, "targetSdk", module_yaml))
    version_name = read_yaml_scalar(text, "versionName", module_yaml)
    version_code = read_yaml_scalar(text, "versionCode", module_yaml)
    return {
        "applicationId": application_id,
        "minSdk": min_sdk,
        "targetSdk": target_sdk,
        "versionName": version_name,
        "versionCode": version_code,
    }


def find_unique(preferred: list[Path], fallback: list[Path], description: str, hint: str) -> Path:
    for path in preferred:
        if path.is_file() and path.stat().st_size > 0:
            return path.resolve()
    for path in fallback:
        if path.is_file() and path.stat().st_size > 0:
            return path.resolve()
    raise BuildError(f"Missing {description} ({hint})")


def locate_app_apk(root: Path, explicit: str | None) -> Path:
    if explicit:
        path = Path(explicit).expanduser().resolve()
        if not path.is_file():
            raise BuildError(f"App APK does not exist: {path}")
        return path
    task_dir = root / "build" / "tasks" / "_app_buildAndroidDebug"
    candidates = sorted(
        (path for path in task_dir.rglob("*.apk") if path.is_file() and "test" not in path.name.lower()),
        key=lambda path: (len(path.parts), str(path)),
    ) if task_dir.is_dir() else []
    if not candidates:
        raise BuildError(
            "Missing debug APK under build/tasks/_app_buildAndroidDebug; run `./kotlin build -m app -v debug` first"
        )
    return candidates[0].resolve()


def locate_jar(root: Path, prefixes: tuple[str, ...], preferred_names: tuple[str, ...], description: str) -> Path:
    tasks = root / "build" / "tasks"
    directories = sorted(
        (
            path
            for path in tasks.iterdir()
            if path.is_dir() and any(path.name.startswith(prefix) for prefix in prefixes) and "Debug" in path.name
        )
        if tasks.is_dir()
        else []
    )
    jars = [jar for directory in directories for jar in directory.rglob("*.jar") if jar.is_file()]
    preferred = [jar for name in preferred_names for jar in jars if jar.name == name]
    return find_unique(preferred, sorted(jars), description, "run `./kotlin build -m app -v debug` first")


def badging(aapt2: Path, apk: Path) -> str:
    return run_command([aapt2, "dump", "badging", apk], check=True).stdout or ""


def verify_app_apk(app_apk: Path, aapt2: Path, config: dict[str, Any]) -> None:
    output = badging(aapt2, app_apk)
    expected = (
        f"package: name='{config['applicationId']}'",
        f"versionCode='{config['versionCode']}'",
        f"versionName='{config['versionName']}'",
        f"minSdkVersion:'{config['minSdk']}'",
        f"targetSdkVersion:'{config['targetSdk']}'",
    )
    for marker in expected:
        if marker not in output:
            raise BuildError(f"App APK {app_apk} does not match app/module.yaml (missing {marker!r})")
    print(f"App APK verified: {app_apk} ({config['versionName']} / {config['versionCode']})")


def apk_certificate_digest(apksigner: Path, apk: Path) -> str:
    process = run_command([apksigner, "verify", "--print-certs", apk], check=False)
    output = process.stdout or ""
    digests = re.findall(r"certificate SHA-256 digest:\s*([0-9a-fA-F]{64})", output)
    if process.returncode != 0 or not digests:
        raise BuildError(f"APK is not correctly signed or has no signer: {apk}")
    if len(set(digest.lower() for digest in digests)) != 1:
        raise BuildError(f"APK has multiple signer certificates: {apk}")
    return digests[0].lower()


def ensure_keystore(args: argparse.Namespace) -> tuple[Path, str]:
    keytool = find_jdk_tool("keytool")
    keystore = Path(args.keystore).expanduser()
    if not keystore.is_file():
        keystore.parent.mkdir(parents=True, exist_ok=True)
        print(f"Generating standard Android debug keystore: {keystore}", flush=True)
        run_command(
            [
                keytool,
                "-genkeypair",
                "-keystore",
                keystore,
                "-storepass",
                args.ks_pass,
                "-alias",
                args.ks_alias,
                "-keypass",
                args.key_pass,
                "-keyalg",
                "RSA",
                "-keysize",
                "2048",
                "-validity",
                "10000",
                "-dname",
                "CN=Android Debug,O=Android,C=US",
            ]
        )
    process = run_command(
        [
            keytool,
            "-list",
            "-v",
            "-keystore",
            keystore,
            "-storepass",
            args.ks_pass,
            "-alias",
            args.ks_alias,
        ],
        check=False,
    )
    output = process.stdout or ""
    match = re.search(r"(?:^|\n)\s*SHA256:\s*([0-9A-Fa-f:]+)", output)
    if process.returncode != 0 or not match:
        raise BuildError(f"Cannot read certificate {args.ks_alias!r} from keystore {keystore}")
    digest = match.group(1).replace(":", "").lower()
    if not re.fullmatch(r"[0-9a-f]{64}", digest):
        raise BuildError(f"Invalid SHA-256 digest for keystore certificate: {digest}")
    return keystore, digest


def candidate_relative_paths(group: str, artifact: str, version: str, extension: str) -> list[Path]:
    base = Path(*group.split("."))
    paths = [base / artifact / version / f"{artifact}-{version}.{extension}"]
    if extension == "jar":
        paths.append(base / f"{artifact}-jvm" / version / f"{artifact}-jvm-{version}.jar")
    return paths


def validate_archive(data: bytes, extension: str, coordinate: str) -> None:
    try:
        with ZipFile(BytesIO(data)) as archive:
            names = archive.namelist()
            if not names:
                raise BuildError(f"Empty archive for dependency {coordinate}")
            if extension == "aar":
                if "classes.jar" not in names:
                    raise BuildError(f"AAR dependency {coordinate} has no classes.jar")
                classes = archive.read("classes.jar")
                if not classes:
                    raise BuildError(f"AAR dependency {coordinate} has empty classes.jar")
                with ZipFile(BytesIO(classes)) as classes_archive:
                    if not any(name.endswith(".class") for name in classes_archive.namelist()):
                        raise BuildError(f"AAR dependency {coordinate} classes.jar has no classes")
            elif not any(name.endswith(".class") for name in names):
                raise BuildError(f"JAR dependency {coordinate} has no classes")
    except BadZipFile as error:
        raise BuildError(f"Invalid archive for dependency {coordinate}: {error}") from error


def fetch_url(url: str) -> bytes:
    request = Request(url, headers={"User-Agent": "zhihu-plus-plus-instrumentation"})
    try:
        with urlopen(request, timeout=60) as response:
            return response.read()
    except HTTPError as error:
        if error.code == 404:
            raise
        raise BuildError(f"HTTP {error.code} while downloading {url}") from error
    except URLError as error:
        raise BuildError(f"Network error while downloading {url}: {error.reason}") from error


def verify_remote_checksum(url: str, data: bytes) -> None:
    try:
        checksum_text = fetch_url(url + ".sha1").decode("utf-8", errors="replace").strip()
    except HTTPError as error:
        if error.code == 404:
            raise BuildError(f"Missing SHA-1 checksum for {url}: HTTP 404") from error
        raise
    parts = checksum_text.split()
    digest_text = parts[0] if parts else ""
    if not re.fullmatch(r"[0-9a-fA-F]{40}", digest_text):
        raise BuildError(f"Invalid SHA-1 checksum for {url}: {checksum_text!r}")
    actual = hashlib.sha1(data).hexdigest()
    if actual != digest_text.lower():
        raise BuildError(f"SHA-1 mismatch for {url}: expected {digest_text}, got {actual}")


def resolve_dependency(
    coordinate: tuple[str, str, str, str],
    m2_cache: Path,
    download_root: Path,
) -> tuple[Path, str]:
    group, artifact, version, extension = coordinate
    label = f"{group}:{artifact}:{version}"
    relative_paths = candidate_relative_paths(group, artifact, version, extension)
    for relative in relative_paths:
        path = m2_cache / relative
        if path.is_file() and path.stat().st_size > 0:
            validate_archive(path.read_bytes(), extension, label)
            return path, f"Toolchain cache ({m2_cache})"
    for relative in relative_paths:
        path = download_root / relative
        if path.is_file() and path.stat().st_size > 0:
            validate_archive(path.read_bytes(), extension, label)
            return path, f"build cache ({download_root})"
    errors = []
    for repository in MAVEN_REPOSITORIES:
        for relative in relative_paths:
            url = f"{repository}/{relative.as_posix()}"
            try:
                data = fetch_url(url)
            except HTTPError as error:
                if error.code == 404:
                    errors.append(url)
                    continue
                raise
            verify_remote_checksum(url, data)
            validate_archive(data, extension, label)
            destination = download_root / relative
            destination.parent.mkdir(parents=True, exist_ok=True)
            destination.write_bytes(data)
            return destination, f"downloaded from {url}"
    raise BuildError(
        f"Unable to resolve dependency {label}: not in {m2_cache} and not downloadable from "
        f"{', '.join(MAVEN_REPOSITORIES)} (checked {len(errors)} paths)"
    )


def resolve_dependency_coordinates(root: Path, args: argparse.Namespace) -> list[tuple[str, str, str, str]]:
    if args.dependencies_file is not None:
        try:
            dependency_text = args.dependencies_file.expanduser().read_text(encoding="utf-8")
        except OSError as error:
            raise BuildError(f"Cannot read dependency graph file {args.dependencies_file}: {error}") from error
    else:
        command = [
            str(root / "kotlin"),
            "show",
            "dependencies",
            "-m",
            "sentence_embeddings",
            "--include-tests",
            "--scope",
            "runtime",
        ]
        try:
            result = subprocess.run(
                command,
                cwd=root,
                text=True,
                stdout=subprocess.PIPE,
                stderr=subprocess.PIPE,
                check=False,
                timeout=300,
            )
        except subprocess.TimeoutExpired as error:
            raise BuildError(f"Timed out reading Toolchain dependency graph: {' '.join(command)}") from error
        except OSError as error:
            raise BuildError(f"Failed to run Toolchain dependency graph command: {error}") from error
        if result.returncode != 0:
            raise BuildError(
                f"Failed to read Toolchain dependency graph (exit {result.returncode}): {result.stderr.strip()}"
            )
        dependency_text = result.stdout
    versions = {
        (group, artifact): version
        for group, artifact, version in parse_dependency_graph(dependency_text)
    }
    coordinates = []
    missing = []
    for group, artifact, extension in REQUIRED_DEPENDENCIES:
        version = versions.get((group, artifact))
        if not version or version == "unspecified":
            missing.append(f"{group}:{artifact}")
            continue
        coordinates.append((group, artifact, version, extension))
    if missing:
        raise BuildError(
            "Toolchain dependency graph is missing required test coordinates: " + ", ".join(missing)
        )
    return coordinates


def resolve_dependencies(
    root: Path,
    m2_cache: Path,
    coordinates: list[tuple[str, str, str, str]],
) -> list[tuple[tuple[str, str, str, str], Path, str]]:
    if not m2_cache.is_dir():
        raise BuildError(f"Toolchain Maven cache directory does not exist: {m2_cache}")
    download_root = root / "build" / "instrumentation-deps"
    resolved = []
    for coordinate in coordinates:
        path, source = resolve_dependency(coordinate, m2_cache, download_root)
        resolved.append((coordinate, path, source))
        print(f"Dependency {coordinate[0]}:{coordinate[1]}:{coordinate[2]} -> {path} [{source}]")
    return resolved


def extract_dependency_jars(
    resolved: list[tuple[tuple[str, str, str, str], Path, str]],
    deps_dir: Path,
) -> list[Path]:
    deps_dir.mkdir(parents=True, exist_ok=True)
    jars = []
    for (group, artifact, version, extension), path, _source in resolved:
        if extension == "aar":
            destination = deps_dir / f"{group.replace('.', '_')}-{artifact}-{version}.jar"
            with ZipFile(path) as archive:
                classes = archive.read("classes.jar")
            destination.write_bytes(classes)
            validate_archive(classes, "jar", f"{group}:{artifact}:{version}")
            jars.append(destination)
        else:
            jars.append(path)
    return jars


def read_expected_tests(source: Path) -> list[str]:
    if not source.is_file():
        raise BuildError(f"Test source not found: {source}")
    text = source.read_text(encoding="utf-8")
    names = re.findall(
        r"@Test\b(?:\s*\([^)]*\))?\s*(?:@[^\n]+\n\s*)*public\s+void\s+([A-Za-z_$][\w$]*)\s*\(",
        text,
    )
    unique = list(dict.fromkeys(names))
    if len(unique) != EXPECTED_TEST_COUNT:
        raise BuildError(f"Expected {EXPECTED_TEST_COUNT} @Test methods in {source}, found {unique}")
    return unique


def create_test_manifest(path: Path, config: dict[str, Any]) -> None:
    path.write_text(
        f"""<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="{TEST_PACKAGE}">
    <uses-sdk android:minSdkVersion="{config['minSdk']}" android:targetSdkVersion="{config['targetSdk']}" />
    <application android:label="HFTokenizer Instrumentation Test" android:debuggable="true" />
    <instrumentation
        android:name="{RUNNER}"
        android:targetPackage="{config['applicationId']}" />
</manifest>
""",
        encoding="utf-8",
    )


def add_dex_to_apk(base_apk: Path, dex_dir: Path, target_apk: Path) -> None:
    dex_files = sorted(dex_dir.glob("classes*.dex"))
    if not dex_files:
        raise BuildError(f"D8 produced no classes*.dex in {dex_dir}")
    with ZipFile(base_apk) as source, ZipFile(target_apk, "w") as destination:
        for info in source.infolist():
            if info.filename.startswith("classes") and info.filename.endswith(".dex"):
                continue
            destination.writestr(info, source.read(info.filename))
        for dex in dex_files:
            destination.write(dex, dex.name)


def verify_test_apk(
    test_apk: Path,
    aapt2: Path,
    apksigner: Path,
    expected_cert: str,
) -> None:
    output = badging(aapt2, test_apk)
    for marker in (f"package: name='{TEST_PACKAGE}'", "minSdkVersion:'27'"):
        if marker not in output:
            raise BuildError(f"Test APK {test_apk} is missing {marker!r}")
    manifest = run_command(
        [aapt2, "dump", "xmltree", "--file", "AndroidManifest.xml", test_apk],
        check=True,
    ).stdout or ""
    if RUNNER not in manifest:
        raise BuildError(f"Test APK manifest is missing instrumentation runner {RUNNER}")
    if f'targetPackage' not in manifest or TARGET_PACKAGE not in manifest:
        raise BuildError(f"Test APK manifest is missing targetPackage {TARGET_PACKAGE}")
    descriptor = TEST_CLASS.replace(".", "/")
    descriptor_token = f"L{descriptor};".encode()
    with ZipFile(test_apk) as archive:
        dex_names = [name for name in archive.namelist() if name.startswith("classes") and name.endswith(".dex")]
        if not dex_names:
            raise BuildError("Test APK has no classes.dex")
        if not any(descriptor_token in archive.read(name) for name in dex_names):
            raise BuildError(f"Test APK dex does not contain {TEST_CLASS}")
    test_cert = apk_certificate_digest(apksigner, test_apk)
    if test_cert != expected_cert:
        raise BuildError("Test APK signing certificate does not match the app debug certificate")
    print(f"Test APK verified: {test_apk} (package={TEST_PACKAGE}, minSdk=27, runner={RUNNER})")


def build_test_apk(
    args: argparse.Namespace,
    root: Path,
    config: dict[str, Any],
    app_apk: Path,
    app_jar: Path,
    module_jar: Path,
    test_source: Path,
    build_tools: Path,
    platform_jar: Path,
    keystore: Path,
    keystore_digest: str,
) -> Path:
    aapt2 = build_tools / "aapt2"
    d8 = build_tools / "d8"
    zipalign = build_tools / "zipalign"
    apksigner = build_tools / "apksigner"
    javac = find_jdk_tool("javac")

    app_digest = apk_certificate_digest(apksigner, app_apk)
    if app_digest != keystore_digest:
        raise BuildError(
            "App debug APK signing certificate does not match the debug keystore; refusing to sign with a different key "
            f"(app={app_digest}, keystore={keystore_digest})"
        )

    work = root / "build" / "instrumentation-test"
    if work.exists():
        shutil.rmtree(work)
    classes_dir = work / "classes"
    deps_dir = work / "deps"
    dex_dir = work / "dex"
    for directory in (classes_dir, deps_dir, dex_dir):
        directory.mkdir(parents=True, exist_ok=True)

    manifest = work / "AndroidManifest.xml"
    create_test_manifest(manifest, config)
    base_apk = work / "unsigned-base.apk"
    run_command(
        [
            aapt2,
            "link",
            "-o",
            base_apk,
            "--manifest",
            manifest,
            "-I",
            platform_jar,
            "--min-sdk-version",
            str(config["minSdk"]),
            "--target-sdk-version",
            str(config["targetSdk"]),
        ]
    )

    m2_cache = args.m2_cache.expanduser() if args.m2_cache else default_m2_cache()
    coordinates = resolve_dependency_coordinates(root, args)
    resolved = resolve_dependencies(root, m2_cache, coordinates)
    dependency_jars = extract_dependency_jars(resolved, deps_dir)

    compile_classpath = os.pathsep.join(
        str(path) for path in (app_jar, module_jar, platform_jar, *dependency_jars)
    )
    run_command(
        [
            javac,
            "--release",
            "17",
            "-encoding",
            "UTF-8",
            "-classpath",
            compile_classpath,
            "-d",
            classes_dir,
            test_source,
        ]
    )
    test_classes = work / "test-classes.jar"
    class_files = sorted(classes_dir.rglob("*.class"))
    if not class_files:
        raise BuildError(f"javac produced no classes for {test_source}")
    with ZipFile(test_classes, "w") as archive:
        for class_file in class_files:
            archive.write(class_file, class_file.relative_to(classes_dir).as_posix())

    # D8 cannot read the Java 25 bytecode of the app/module jars. They are only used
    # by javac above; D8 receives the test classes and test runtime dependencies.
    run_command(
        [
            d8,
            "--release",
            "--min-api",
            str(config["minSdk"]),
            "--lib",
            platform_jar,
            "--output",
            dex_dir,
            test_classes,
            *dependency_jars,
        ]
    )

    unaligned = work / "unsigned.apk"
    add_dex_to_apk(base_apk, dex_dir, unaligned)
    aligned = work / "aligned.apk"
    run_command([zipalign, "-f", "4", unaligned, aligned])
    test_apk = root / "build" / "instrumentation" / "HFTokenizerInstrumentedTest-debug.apk"
    test_apk.parent.mkdir(parents=True, exist_ok=True)
    run_command(
        [
            apksigner,
            "sign",
            "--ks",
            keystore,
            "--ks-key-alias",
            args.ks_alias,
            "--ks-pass",
            f"pass:{args.ks_pass}",
            "--key-pass",
            f"pass:{args.key_pass}",
            "--out",
            test_apk,
            aligned,
        ]
    )
    verify_test_apk(test_apk, aapt2, apksigner, app_digest)
    return test_apk


def resolve_serial(adb: Path, explicit: str | None) -> str:
    serial = explicit or os.environ.get("ANDROID_SERIAL")
    if serial:
        print(f"Using device serial: {serial}")
        return serial
    output = run_command([adb, "devices"], check=True).stdout or ""
    devices = []
    for line in output.splitlines():
        parts = line.split()
        if len(parts) >= 2 and parts[1] == "device":
            devices.append(parts[0])
    if len(devices) == 1:
        print(f"Using unique connected device: {devices[0]}")
        return devices[0]
    if not devices:
        raise BuildError("No connected Android device; set ANDROID_SERIAL or pass --serial")
    raise BuildError(f"Multiple connected Android devices ({', '.join(devices)}); set ANDROID_SERIAL or pass --serial")


def adb_command(adb: Path, serial: str, *arguments: str) -> list[str]:
    return [str(adb), "-s", serial, *arguments]


def install_apk(adb: Path, serial: str, apk: Path, label: str) -> None:
    process = run_command(adb_command(adb, serial, "install", "-r", "-t", str(apk)), check=False)
    output = process.stdout or ""
    if process.returncode == 0 and "Success" in output:
        print(f"Installed {label}: {apk}")
        return
    lowered = output.lower()
    if "update_incompatible" in lowered or "signatures do not match" in lowered or "signature" in lowered:
        raise BuildError(
            f"{label} is signature-incompatible with the installed application; refusing to uninstall or clear data. "
            f"adb output: {output.strip()}"
        )
    raise BuildError(f"Failed to install {label} {apk}: {output.strip()}")


def parse_time(output: str) -> str:
    match = re.search(r"^Time:\s*([0-9.]+)\s*$", output, re.MULTILINE)
    return match.group(1) if match else "0"


def parse_instrumentation_output(output: str, expected_tests: list[str]) -> tuple[dict[str, dict[str, str]], str | None]:
    results: dict[str, dict[str, str]] = {}
    fields: dict[str, str] = {}
    current_key: str | None = None

    def finish_block(code: int) -> None:
        nonlocal fields, current_key
        test_name = fields.get("test")
        if test_name is not None and code != 1:
            status = {0: "passed", -2: "failure", -1: "error", -3: "skipped"}.get(code, "error")
            message = fields.get("stack") or fields.get("stream") or f"status code {code}"
            results[test_name] = {"status": status, "message": message.strip(), "clazz": fields.get("class", "")}
        fields = {}
        current_key = None

    for raw_line in output.splitlines():
        line = raw_line.rstrip("\r")
        if line.startswith("INSTRUMENTATION_STATUS: "):
            body = line[len("INSTRUMENTATION_STATUS: "):]
            if "=" in body:
                key, value = body.split("=", 1)
                fields[key] = value
                current_key = key
            else:
                fields[body] = ""
                current_key = body
        elif line.startswith("INSTRUMENTATION_STATUS_CODE: "):
            try:
                code = int(line.split(":", 1)[1].strip())
            except ValueError:
                code = -1
            finish_block(code)
        elif line.startswith("INSTRUMENTATION_RESULT: "):
            current_key = None
        elif current_key is not None and line:
            fields[current_key] = fields.get(current_key, "") + "\n" + line
        elif line.startswith("INSTRUMENTATION_CODE: "):
            current_key = None

    summary_match = re.search(r"OK \((\d+) tests?\)", output)
    summary_count = int(summary_match.group(1)) if summary_match else None
    canonical: dict[str, dict[str, str]] = {}
    for name in expected_tests:
        result = results.get(name)
        if result is None:
            canonical[name] = {"status": "error", "message": "test did not report a result", "clazz": TEST_CLASS}
        elif result["status"] == "passed" and result["clazz"] != TEST_CLASS:
            canonical[name] = {
                "status": "error",
                "message": f"unexpected test class: {result['clazz']}",
                "clazz": result["clazz"],
            }
        else:
            canonical[name] = result
    for name, result in results.items():
        if name not in canonical:
            canonical[name] = {
                "status": "error",
                "message": f"unexpected test reported: {name}",
                "clazz": result["clazz"],
            }
    failures = [name for name, result in canonical.items() if result["status"] != "passed"]
    if summary_match is None:
        failure = "Instrumentation output has no OK (N tests) summary"
    elif summary_count != EXPECTED_TEST_COUNT:
        failure = f"Instrumentation reported {summary_count} tests, expected {EXPECTED_TEST_COUNT}"
    elif failures:
        failure = f"Instrumentation tests failed or missing: {', '.join(sorted(failures))}"
    else:
        failure = None
    return canonical, failure


def write_junit_xml(report_path: Path, results: dict[str, dict[str, str]], elapsed: str) -> None:
    failures = sum(1 for result in results.values() if result["status"] == "failure")
    errors = sum(1 for result in results.values() if result["status"] == "error")
    skipped = sum(1 for result in results.values() if result["status"] == "skipped")
    suite = ET.Element(
        "testsuite",
        {
            "name": TEST_CLASS,
            "tests": str(len(results)),
            "failures": str(failures),
            "errors": str(errors),
            "skipped": str(skipped),
            "time": elapsed,
        },
    )
    for name, result in results.items():
        testcase = ET.SubElement(
            suite,
            "testcase",
            {"classname": TEST_CLASS, "name": name, "time": elapsed if len(results) == 1 else "0"},
        )
        if result["status"] == "failure":
            child = ET.SubElement(testcase, "failure", {"message": result["message"][:500] or "test failed"})
            child.text = result["message"]
        elif result["status"] == "error":
            child = ET.SubElement(testcase, "error", {"message": result["message"][:500] or "test error"})
            child.text = result["message"]
        elif result["status"] == "skipped":
            ET.SubElement(testcase, "skipped")
    report_path.parent.mkdir(parents=True, exist_ok=True)
    tree = ET.ElementTree(suite)
    ET.indent(tree, space="  ")
    tree.write(report_path, encoding="utf-8", xml_declaration=True)
    with report_path.open("a", encoding="utf-8") as handle:
        handle.write("\n")


def run_instrumentation(
    args: argparse.Namespace,
    root: Path,
    app_apk: Path,
    test_apk: Path,
    expected_tests: list[str],
    context: dict[str, Any],
) -> None:
    adb = resolve_adb(resolve_sdk(args))
    serial = resolve_serial(adb, args.serial)
    context["adb"] = adb
    context["serial"] = serial
    if not args.skip_install:
        if not args.skip_app_install:
            install_apk(adb, serial, app_apk, "app APK")
        install_apk(adb, serial, test_apk, "test APK")
        context["test_installed"] = True
    command = adb_command(
        adb,
        serial,
        "shell",
        "am",
        "instrument",
        "-w",
        "-r",
        "-e",
        "class",
        TEST_CLASS,
        f"{TEST_PACKAGE}/{RUNNER}",
    )
    process = run_command(command, check=False)
    output = process.stdout or ""
    report_dir = root / "build" / "reports" / "instrumentation"
    report_dir.mkdir(parents=True, exist_ok=True)
    raw_log = report_dir / "instrumentation.log"
    raw_log.write_text(output, encoding="utf-8")
    results, failure = parse_instrumentation_output(output, expected_tests)
    elapsed = parse_time(output)
    report_path = report_dir / "TEST-HFTokenizerInstrumentedTest.xml"
    write_junit_xml(report_path, results, elapsed)
    print(f"Instrumentation log: {raw_log}")
    print(f"Instrumentation JUnit XML: {report_path}")
    if process.returncode != 0:
        failure = failure or f"am instrument exited with code {process.returncode}"
    if failure:
        raise BuildError(failure)
    print(f"Instrumentation passed: {len(results)} tests")


def cleanup_test_package(adb: Path, serial: str) -> None:
    process = run_command(adb_command(adb, serial, "uninstall", TEST_PACKAGE), check=False)
    output = process.stdout or ""
    if process.returncode != 0 or "Success" not in output:
        raise BuildError(f"Failed to uninstall test package {TEST_PACKAGE}: {output.strip()}")


def parse_args(argv: list[str] | None = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--project-root", type=Path, default=DEFAULT_ROOT)
    parser.add_argument("--app-apk", type=Path)
    parser.add_argument("--app-jar", type=Path)
    parser.add_argument("--module-jar", type=Path)
    parser.add_argument("--test-source", type=Path)
    parser.add_argument("--serial")
    parser.add_argument("--skip-install", action="store_true", help="不安装 app 与测试 APK，直接运行已安装的测试包")
    parser.add_argument("--skip-app-install", action="store_true", help="不安装 app APK，仅安装测试 APK")
    parser.add_argument("--build-only", action="store_true", help="只打包测试 APK，不连接设备")
    parser.add_argument("--android-home")
    parser.add_argument("--build-tools")
    parser.add_argument("--platform-jar")
    parser.add_argument("--m2-cache", type=Path)
    parser.add_argument("--dependencies-file", type=Path, help="从文件读取 `kotlin show dependencies` 输出，不执行 Toolchain")
    parser.add_argument("--keystore", default=str(Path.home() / ".android" / "debug.keystore"))
    parser.add_argument("--ks-alias", default="androiddebugkey")
    parser.add_argument("--ks-pass", default="android")
    parser.add_argument("--key-pass", default="android")
    return parser.parse_args(argv)


def run(args: argparse.Namespace) -> None:
    root = args.project_root.expanduser().resolve()
    if not root.is_dir():
        raise BuildError(f"Project root does not exist: {root}")
    config = read_app_config(root)
    sdk = resolve_sdk(args)
    build_tools = resolve_build_tools(sdk, args.build_tools)
    platform_jar = resolve_platform_jar(sdk, args.platform_jar)

    app_apk = locate_app_apk(root, str(args.app_apk) if args.app_apk else None)
    app_jar = (
        args.app_jar.expanduser().resolve()
        if args.app_jar
        else locate_jar(root, ("_app_jar",), ("app-jvm.jar",), "app JVM jar")
    )
    module_jar = (
        args.module_jar.expanduser().resolve()
        if args.module_jar
        else locate_jar(
            root,
            ("_sentence_embeddings_jar",),
            ("sentence_embeddings-jvm.jar",),
            "sentence_embeddings JVM jar",
        )
    )
    for jar in (app_jar, module_jar):
        if not jar.is_file():
            raise BuildError(f"JAR does not exist: {jar}")
    test_source = (args.test_source.expanduser().resolve() if args.test_source else root / TEST_SOURCE_RELATIVE)
    expected_tests = read_expected_tests(test_source)

    aapt2 = build_tools / "aapt2"
    verify_app_apk(app_apk, aapt2, config)
    keystore, keystore_digest = ensure_keystore(args)
    print(f"Debug keystore: {keystore} (SHA-256 {keystore_digest})")

    test_apk = build_test_apk(
        args,
        root,
        config,
        app_apk,
        app_jar,
        module_jar,
        test_source,
        build_tools,
        platform_jar,
        keystore,
        keystore_digest,
    )
    print(f"Built test APK: {test_apk}")
    if args.build_only:
        print("Build-only mode: skipping device installation and instrumentation")
        return

    context: dict[str, Any] = {"test_installed": False, "adb": None, "serial": None}
    failure: Exception | None = None
    try:
        run_instrumentation(args, root, app_apk, test_apk, expected_tests, context)
    except Exception as error:  # noqa: BLE001 - report build/device failures as one error
        failure = error
    finally:
        if context["test_installed"]:
            try:
                cleanup_test_package(context["adb"], context["serial"])
            except Exception as error:  # noqa: BLE001 - cleanup errors must also fail the run
                failure = failure or error
    if failure is not None:
        raise failure


def main(argv: list[str] | None = None) -> int:
    args = parse_args(argv)
    try:
        run(args)
    except BuildError as error:
        print(f"ERROR: {error}", file=sys.stderr)
        return 1
    except KeyboardInterrupt:
        print("ERROR: interrupted", file=sys.stderr)
        return 130
    return 0


if __name__ == "__main__":
    sys.exit(main())
