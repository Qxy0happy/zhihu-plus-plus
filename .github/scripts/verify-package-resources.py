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

"""Check shipped Android package resources and build metadata without launching the app."""

import argparse
import json
import os
import re
from pathlib import Path, PurePosixPath
import subprocess
import shutil
import sys
import tempfile
from zipfile import ZipFile

sys.path.insert(0, str(Path(__file__).resolve().parents[2] / 'tools'))
from toolchain_support import version_key


def relative_name(name):
    path = PurePosixPath(name)
    if not path.parts or path.is_absolute() or '..' in path.parts or '\\' in name or ':' in name:
        raise RuntimeError(f'Invalid packaged resource path: {name}')
    return path.as_posix()


ANDROID_REQUIRED_LIBRARIES = (
    'android-full:sentence-embeddings-android',
    'android-full:rust:HF-Tokenizers-Android:0.1.0',
)
ANDROID_REQUIRED_PREFIXES = (
    ('tokenizers', ('android-full:rust:tokenizers',)),
    ('cesu8', ('android-full:rust:cesu8', 'android-full:cesu8')),
)
ANDROID_ASSETS = (
    'assets/aboutlibraries.json',
    'assets/zhihu-build-info.properties',
    'assets/article_export_template.html',
    'assets/footnotes.js',
    'assets/click-listener.js',
    'assets/stylesheet.css',
)


def android_module_config(path):
    path = path.resolve(strict=True)
    text = path.read_text(encoding='utf-8')
    values = {}
    for key in ('applicationId', 'minSdk', 'versionCode', 'versionName'):
        match = re.search(rf'^\s*{key}:\s*([^#\s]+)', text, re.MULTILINE)
        if not match:
            raise RuntimeError(f'Missing {key} in {path}')
        values[key] = match.group(1).strip().strip('"\'')
    if not re.fullmatch(r'\d+', values['minSdk']):
        raise RuntimeError(f'Invalid Android minSdk: {values["minSdk"]}')
    return values


def find_android_tool(name):
    sdk = os.environ.get('ANDROID_HOME') or os.environ.get('ANDROID_SDK_ROOT')
    if sdk:
        build_tools = Path(sdk) / 'build-tools'
        if build_tools.is_dir():
            for directory in sorted(
                (entry for entry in build_tools.iterdir() if entry.is_dir()),
                key=lambda entry: version_key(entry.name),
                reverse=True,
            ):
                candidate = directory / name
                if candidate.is_file():
                    return candidate
    found = shutil.which(name)
    if found:
        return Path(found)
    raise RuntimeError(f'Android build-tools {name} not found (set ANDROID_HOME or PATH)')


def verify_android_badging(output, config, apk):
    match = re.search(r"^package: name='([^']+)' versionCode='([^']*)' versionName='([^']*)'", output, re.MULTILINE)
    if not match:
        raise RuntimeError(f'Unable to read package metadata from {apk}')
    package, version_code, version_name = match.groups()
    if package != config['applicationId']:
        raise RuntimeError(f'APK package {package} != {config["applicationId"]}')
    if version_code != config['versionCode']:
        raise RuntimeError(f'APK versionCode {version_code} != {config["versionCode"]}')
    if version_name != config['versionName']:
        raise RuntimeError(f'APK versionName {version_name} != {config["versionName"]}')
    min_sdk = re.search(r"minSdkVersion:'(\d+)'", output)
    if not min_sdk or min_sdk.group(1) != config['minSdk']:
        raise RuntimeError(f'APK minSdkVersion does not match {config["minSdk"]}')


def verify_android_elf(data, name, expected_machine=None):
    if len(data) < 20 or data[:4] != b'\x7fELF':
        raise RuntimeError(f'Native library is not ELF: {name}')
    if data[4] != 2 or data[5] != 1:
        raise RuntimeError(f'Native library is not ELF64 little-endian: {name}')
    machine = int.from_bytes(data[18:20], 'little')
    if expected_machine is not None and machine != expected_machine:
        raise RuntimeError(f'Native library {name} has ELF machine {machine}, expected {expected_machine}')


def verify_android_license_manifest(manifest):
    if not isinstance(manifest, dict) or not isinstance(manifest.get('libraries'), list) or not manifest['libraries']:
        raise RuntimeError('Invalid or empty aboutlibraries.json libraries')
    if not isinstance(manifest.get('licenses'), dict) or not manifest['licenses']:
        raise RuntimeError('Invalid or empty aboutlibraries.json licenses')
    licenses = manifest['licenses']
    for key, entry in licenses.items():
        if not isinstance(entry, dict) or not isinstance(entry.get('content'), str) or not entry['content'].strip():
            raise RuntimeError(f'Empty packaged license content: {key}')
    identifiers = set()
    for library in manifest['libraries']:
        if not isinstance(library, dict) or not isinstance(library.get('uniqueId'), str) or not library['uniqueId']:
            raise RuntimeError('Invalid library entry in aboutlibraries.json')
        identifier = library['uniqueId']
        if identifier in identifiers:
            raise RuntimeError(f'Duplicate packaged library: {identifier}')
        identifiers.add(identifier)
        references = library.get('licenses')
        if not isinstance(references, list) or not references:
            raise RuntimeError(f'Missing packaged license references: {identifier}')
        for reference in references:
            entry = licenses.get(reference)
            if not isinstance(entry, dict) or not isinstance(entry.get('content'), str) or not entry['content'].strip():
                raise RuntimeError(f'Missing or empty packaged license content: {identifier} -> {reference}')
    for identifier in ANDROID_REQUIRED_LIBRARIES:
        if identifier not in identifiers:
            raise RuntimeError(f'Missing required Android Full library: {identifier}')
    for label, prefixes in ANDROID_REQUIRED_PREFIXES:
        if not any(identifier.startswith(prefix) for identifier in identifiers for prefix in prefixes):
            raise RuntimeError(f'Missing required Android Full library: {label}')


def verify_android_contents(apk, config):
    with ZipFile(apk) as archive:
        names = archive.namelist()
        if len(names) != len(set(names)):
            raise RuntimeError('APK contains duplicate entries')

        def read(name):
            safe = relative_name(name)
            try:
                data = archive.read(safe)
            except KeyError as error:
                raise RuntimeError(f'Missing packaged resource: {name}') from error
            if not data:
                raise RuntimeError(f'Empty packaged resource: {name}')
            return data

        for name in ANDROID_ASSETS:
            read(name)
        if not any(
            name.startswith('assets/composeResources/')
            and not name.endswith('/')
            and archive.getinfo(name).file_size > 0
            for name in names
        ):
            raise RuntimeError('Missing Compose resources under assets/composeResources/')
        manifest = json.loads(read('assets/aboutlibraries.json'))
        verify_android_license_manifest(manifest)
        properties = {}
        for line in read('assets/zhihu-build-info.properties').decode('utf-8').splitlines():
            line = line.strip()
            if not line or line.startswith('#'):
                continue
            if '=' not in line:
                raise RuntimeError(f'Invalid build info line: {line}')
            key, value = line.split('=', 1)
            properties[key.strip()] = value.strip()
        if properties.get('versionName') != config['versionName']:
            raise RuntimeError('zhihu-build-info.properties versionName does not match app/module.yaml')
        if properties.get('versionCode') != config['versionCode']:
            raise RuntimeError('zhihu-build-info.properties versionCode does not match app/module.yaml')
        if not properties.get('gitHash', '').strip():
            raise RuntimeError('zhihu-build-info.properties gitHash is empty')
        unexpected_native = [
            name for name in names
            if name.startswith('lib/') and not name.startswith('lib/arm64-v8a/')
        ]
        if unexpected_native:
            raise RuntimeError(f'Unexpected packaged native library: {unexpected_native[0]}')
        for native_name in (
            'lib/arm64-v8a/libhftokenizer.so',
            'lib/arm64-v8a/libLiteRt.so',
            'lib/arm64-v8a/liblitert_jni.so',
            'lib/arm64-v8a/libLiteRtClGlAccelerator.so',
        ):
            verify_android_elf(read(native_name), native_name, 183)
        forbidden_native = [name for name in names if PurePosixPath(name).name == 'libonnxruntime.so']
        if forbidden_native:
            raise RuntimeError(f'Unexpected packaged native library: {forbidden_native[0]}')


def verify_android_signature(apksigner, apk):
    process = subprocess.run(
        [str(apksigner), 'verify', '--print-certs', str(apk)],
        capture_output=True,
        text=True,
        check=False,
    )
    output = process.stdout + process.stderr
    if process.returncode != 0:
        raise RuntimeError(f'APK signature verification failed: {output.strip()}')
    if 'certificate SHA-256 digest:' not in output:
        raise RuntimeError(f'apksigner did not report a signer certificate: {apk}')


def verify_android_apk(apk, module_yaml, variant=None, require_signed=False):
    apk = apk.resolve(strict=True)
    config = android_module_config(module_yaml)
    aapt2 = find_android_tool('aapt2')
    process = subprocess.run(
        [str(aapt2), 'dump', 'badging', str(apk)],
        capture_output=True,
        text=True,
        check=False,
    )
    if process.returncode != 0:
        raise RuntimeError(f'aapt2 failed to read {apk}: {(process.stdout + process.stderr).strip()}')
    verify_android_badging(process.stdout, config, apk)
    verify_android_contents(apk, config)
    signed = False
    if require_signed or variant == 'release':
        verify_android_signature(find_android_tool('apksigner'), apk)
        signed = True
    print(
        f'Android APK {apk.name}: {config["applicationId"]} {config["versionName"]} ({config["versionCode"]}), '
        f'minSdk {config["minSdk"]}, Android Full license manifest, assets and native libraries verified'
        + ('; signed APK verified' if signed else '')
    )


def self_check():
    def reject(action):
        try:
            action()
        except (RuntimeError, FileNotFoundError, KeyError):
            return
        raise AssertionError('Incomplete package accepted')

    for name in ('../escape', '/absolute', 'C:/escape', 'a\\b'):
        reject(lambda: relative_name(name))
    with tempfile.TemporaryDirectory(prefix='zhpp-resources-self-check-') as temporary:
        root = Path(temporary)
        android_config = dict(
            applicationId='com.github.qxy0happy.zhihuplusnext',
            minSdk='27',
            versionName='1.2.3',
            versionCode='42',
        )
        android_module = root / 'android-module.yaml'
        android_module.write_text(
            'settings:\n  android:\n    applicationId: com.github.qxy0happy.zhihuplusnext\n'
            '    minSdk: 27\n    versionCode: 42\n    versionName: "1.2.3"\n'
        )
        assert android_module_config(android_module) == android_config
        android_badging = (
            "package: name='com.github.qxy0happy.zhihuplusnext' versionCode='42' versionName='1.2.3'\n"
            "minSdkVersion:'27'\n"
        )
        verify_android_badging(android_badging, android_config, root / 'android-fixture.apk')
        reject(lambda: verify_android_badging(
            android_badging.replace("minSdkVersion:'27'", "minSdkVersion:'24'"),
            android_config,
            root / 'android-fixture.apk',
        ))
        android_manifest = dict(
            libraries=[
                dict(uniqueId='android-full:sentence-embeddings-android', licenses=['l1']),
                dict(uniqueId='android-full:rust:HF-Tokenizers-Android:0.1.0', licenses=['l1']),
                dict(uniqueId='android-full:rust:tokenizers:0.1.0', licenses=['l1']),
                dict(uniqueId='android-full:rust:cesu8:1.1.0', licenses=['l1']),
            ],
            licenses={'l1': dict(content='fixture license')},
        )

        def fake_elf(machine):
            data = bytearray(64)
            data[:6] = b'\x7fELF\x02\x01'
            data[18:20] = machine.to_bytes(2, 'little')
            return bytes(data)

        def write_android_apk(path, entries):
            with ZipFile(path, 'w') as archive:
                for name, data in entries.items():
                    if data is not None:
                        archive.writestr(name, data)

        android_entries = {
            'assets/aboutlibraries.json': json.dumps(android_manifest).encode(),
            'assets/zhihu-build-info.properties': b'versionName=1.2.3\nversionCode=42\ngitHash=fixture\n',
            'assets/article_export_template.html': b'html',
            'assets/footnotes.js': b'js',
            'assets/click-listener.js': b'js',
            'assets/stylesheet.css': b'css',
            'assets/composeResources/example/file.txt': b'resource',
            'lib/arm64-v8a/libhftokenizer.so': fake_elf(183),
            'lib/arm64-v8a/libLiteRt.so': fake_elf(183),
            'lib/arm64-v8a/liblitert_jni.so': fake_elf(183),
            'lib/arm64-v8a/libLiteRtClGlAccelerator.so': fake_elf(183),
        }
        android_apk = root / 'android-fixture.apk'
        write_android_apk(android_apk, android_entries)
        verify_android_contents(android_apk, android_config)
        for name in (
            'assets/footnotes.js',
            'assets/composeResources/example/file.txt',
            'lib/arm64-v8a/libhftokenizer.so',
            'lib/arm64-v8a/libLiteRt.so',
            'lib/arm64-v8a/liblitert_jni.so',
            'lib/arm64-v8a/libLiteRtClGlAccelerator.so',
        ):
            mutated = dict(android_entries)
            mutated[name] = None
            write_android_apk(android_apk, mutated)
            reject(lambda: verify_android_contents(android_apk, android_config))
        mutated = dict(android_entries)
        mutated['lib/arm64-v8a/libonnxruntime.so'] = fake_elf(183)
        write_android_apk(android_apk, mutated)
        reject(lambda: verify_android_contents(android_apk, android_config))
        mutated = dict(android_entries)
        mutated['lib/x86_64/libhftokenizer.so'] = fake_elf(62)
        write_android_apk(android_apk, mutated)
        reject(lambda: verify_android_contents(android_apk, android_config))
        mutated = dict(android_entries)
        mutated['assets/aboutlibraries.json'] = json.dumps(
            dict(libraries=android_manifest['libraries'], licenses={'l1': dict(content='')})
        ).encode()
        write_android_apk(android_apk, mutated)
        reject(lambda: verify_android_contents(android_apk, android_config))
        mutated = dict(android_entries)
        mutated['assets/aboutlibraries.json'] = json.dumps(
            dict(
                libraries=[item for item in android_manifest['libraries'] if item['uniqueId'] != 'android-full:rust:tokenizers:0.1.0'],
                licenses=android_manifest['licenses'],
            )
        ).encode()
        write_android_apk(android_apk, mutated)
        reject(lambda: verify_android_contents(android_apk, android_config))
        write_android_apk(android_apk, android_entries)

    print('Package resource failure checks passed; no application or runtime executed')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--android-apk', type=Path)
    parser.add_argument('--app-module-yaml', type=Path, default=Path(__file__).resolve().parents[2] / 'app/module.yaml')
    parser.add_argument('--apk-variant', choices=('debug', 'release'))
    parser.add_argument('--require-signed', action='store_true')
    parser.add_argument('--self-check', action='store_true')
    args = parser.parse_args()
    if args.self_check:
        self_check()
    elif args.android_apk:
        verify_android_apk(args.android_apk, args.app_module_yaml, args.apk_variant, args.require_signed)
    else:
        parser.error('--android-apk is required unless --self-check is used')
