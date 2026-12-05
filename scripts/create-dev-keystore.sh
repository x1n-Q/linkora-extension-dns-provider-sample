#!/usr/bin/env bash
set -euo pipefail

root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
keystore="$root/.keys/community-debug.jks"
mkdir -p "$(dirname "$keystore")"

if [[ -f "$keystore" ]]; then
  exit 0
fi

keytool -genkeypair -noprompt \
  -keystore "$keystore" \
  -storepass community-sample \
  -keypass community-sample \
  -alias community-subdomain-sample \
  -keyalg RSA \
  -keysize 3072 \
  -validity 3650 \
  -dname "CN=Linkora Community Subdomain Sample,O=Community Sample,C=PH"
