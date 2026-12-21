#!/usr/bin/env bash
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

set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd -P)"
OUT_DIR="$ROOT/build/signing"

if [[ -z "${signingKey:-}" ]]; then
  if [[ "${PUBLISH_RELEASE:-false}" == "true" ]]; then
    echo "A signing key is required to publish Android release artifacts." >&2
    exit 1
  fi
  echo "signingKey is empty; skipping signing material" >&2
  exit 0
fi

if [[ -z "${keyAlias:-}" || -z "${keyStorePassword:-}" || -z "${keyPassword:-}" ]]; then
  echo "signingKey is set, but keyAlias, keyStorePassword or keyPassword is empty." >&2
  exit 1
fi

mkdir -p "$OUT_DIR"
umask 077
printf '%s' "$signingKey" | tr -d '\r\n' | base64 -d > "$OUT_DIR/keystore.jks"
chmod 600 "$OUT_DIR/keystore.jks"
cat > "$OUT_DIR/keystore.properties" <<PROPS
storeFile=../build/signing/keystore.jks
storePassword=${keyStorePassword}
keyAlias=${keyAlias}
keyPassword=${keyPassword}
PROPS
chmod 600 "$OUT_DIR/keystore.properties"
echo "Wrote signing material to $OUT_DIR (alias=${keyAlias})"
