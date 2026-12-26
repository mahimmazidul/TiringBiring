#!/usr/bin/env bash
# Creates the release signing key and stores it as GitHub Actions secrets.
#
# The point of a single, stable key: Android only installs an APK over an existing one when
# both are signed by the same certificate. A new key means every user has to uninstall first.
#
# Requirements: keytool (any JDK), gh (authenticated with `gh auth login`), base64.
#
#   ./scripts/create-signing-key.sh            # generate + set secrets
#   ./scripts/create-signing-key.sh --dry-run  # generate only, print what to set
#
# Outputs (all gitignored — back them up somewhere safe):
#   signing/release.jks        the keystore. Lose it and you can never update in place again.
#   signing/keystore.properties  what a local `./gradlew assembleRelease` reads.
set -euo pipefail

cd "$(dirname "$0")/.."

alias_name="tiringbiring"
keystore_dir="signing"
keystore_file="$keystore_dir/release.jks"
properties_file="$keystore_dir/keystore.properties"
dry_run="${1:-}"

if [ -f "$keystore_file" ]; then
  echo "A keystore already exists at $keystore_file — refusing to overwrite it."
  echo "Delete it deliberately if you really want a new signing identity."
  exit 1
fi

command -v keytool >/dev/null || { echo "keytool not found; install a JDK"; exit 1; }

mkdir -p "$keystore_dir"
store_password=$(head -c 32 /dev/urandom | base64 | tr -dc 'A-Za-z0-9' | head -c 28)

keytool -genkeypair \
  -keystore "$keystore_file" \
  -storetype PKCS12 \
  -alias "$alias_name" \
  -keyalg RSA \
  -keysize 4096 \
  -validity 10950 \
  -storepass "$store_password" \
  -keypass "$store_password" \
  -dname "CN=TiringBiring, OU=Release, O=TiringBiring, L=Dhaka, C=BD" \
  -noprompt

cat > "$properties_file" <<EOF
storeFile=$keystore_file
storePassword=$store_password
keyAlias=$alias_name
keyPassword=$store_password
EOF

chmod 600 "$keystore_file" "$properties_file"
echo "Created $keystore_file (RSA 4096, valid 30 years, alias $alias_name)."
echo "Back this file up now: updates signed by a different key require a reinstall."

if [ "$dry_run" = "--dry-run" ]; then
  echo
  echo "Dry run — set these yourself:"
  echo "  base64 -w0 $keystore_file | gh secret set SIGNING_KEYSTORE_BASE64"
  echo "  gh secret set SIGNING_STORE_PASSWORD   # value in $properties_file"
  echo "  gh secret set SIGNING_KEY_PASSWORD     # same value"
  echo "  gh secret set SIGNING_KEY_ALIAS        # $alias_name"
  exit 0
fi

command -v gh >/dev/null || {
  echo "gh not installed; set the four secrets by hand (see --dry-run output)."
  exit 1
}

base64 -w0 "$keystore_file" | gh secret set SIGNING_KEYSTORE_BASE64
gh secret set SIGNING_STORE_PASSWORD --body "$store_password"
gh secret set SIGNING_KEY_PASSWORD --body "$store_password"
gh secret set SIGNING_KEY_ALIAS --body "$alias_name"

echo "Secrets set: SIGNING_KEYSTORE_BASE64, SIGNING_STORE_PASSWORD, SIGNING_KEY_PASSWORD, SIGNING_KEY_ALIAS."
echo "Cut a release with: git tag v0.1.0 && git push origin v0.1.0"
