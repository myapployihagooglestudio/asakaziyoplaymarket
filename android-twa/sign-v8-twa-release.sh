#!/usr/bin/env bash
set -euo pipefail

# ASAKA ZIYO v8.0.1 (Build 801) — Production TWA APK & AAB Signing + Pin Verification Script
# Signs the compiled unsigned release APK & AAB from /android-twa with the existing production
# RSA-4096 keystore and strictly verifies the certificate SHA-256 pin before accepting outputs.
# Preserves /android/sign-v7-release.sh untouched for release history & rollback.

PINNED_SHA256="8049b7e65b87ac1e95e7006754475c497b2fb45771c1f4f58b36deefb36c6d2b"
EXPECTED_PACKAGE="uz.asakaziyo.app"
EXPECTED_VERSION_CODE="801"
EXPECTED_VERSION_NAME="8.0.1"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
INPUT_APK="${1:-$SCRIPT_DIR/app/build/outputs/apk/release/ASAKA_ZIYO_TWA_v${EXPECTED_VERSION_NAME}-release-unsigned.apk}"
INPUT_AAB="${2:-$SCRIPT_DIR/app/build/outputs/bundle/release/ASAKA_ZIYO_TWA_v${EXPECTED_VERSION_NAME}-release.aab}"
OUT_DIR="${3:-$SCRIPT_DIR/release-signed}"

OUTPUT_APK="$OUT_DIR/ASAKA_ZIYO_TWA_v${EXPECTED_VERSION_NAME}.apk"
OUTPUT_AAB="$OUT_DIR/ASAKA_ZIYO_TWA_v${EXPECTED_VERSION_NAME}.aab"

KEYSTORE_PATH="${ANDROID_KEYSTORE_PATH:-}"
KEYSTORE_BASE64="${ANDROID_KEYSTORE_BASE64:-}"
KEYSTORE_PASSWORD="${ANDROID_KEYSTORE_PASSWORD:-}"
KEY_ALIAS="${ANDROID_KEY_ALIAS:-asakaziyo}"
KEY_PASSWORD="${ANDROID_KEY_PASSWORD:-$KEYSTORE_PASSWORD}"
TEMP_KEYSTORE=""
TEMP_ALIGNED=""

cleanup() {
  [ -n "$TEMP_KEYSTORE" ] && rm -f "$TEMP_KEYSTORE"
  [ -n "$TEMP_ALIGNED" ] && rm -f "$TEMP_ALIGNED"
}
trap cleanup EXIT

if [ -z "$KEYSTORE_PATH" ] && [ -n "$KEYSTORE_BASE64" ]; then
  TEMP_KEYSTORE="$(mktemp /tmp/asaka-twa-prod-ks-XXXXXX.jks)"
  chmod 600 "$TEMP_KEYSTORE"
  printf '%s' "$KEYSTORE_BASE64" | base64 -d > "$TEMP_KEYSTORE"
  KEYSTORE_PATH="$TEMP_KEYSTORE"
fi

if [ -z "$KEYSTORE_PATH" ] || [ ! -f "$KEYSTORE_PATH" ]; then
  echo "ERROR: Set ANDROID_KEYSTORE_PATH or ANDROID_KEYSTORE_BASE64 for the existing production RSA-4096 keystore." >&2
  exit 1
fi
if [ -z "$KEYSTORE_PASSWORD" ]; then
  echo "ERROR: Set ANDROID_KEYSTORE_PASSWORD (and ANDROID_KEY_PASSWORD if different)." >&2
  exit 1
fi

APKSIGNER="${APKSIGNER_BIN:-$(command -v apksigner || true)}"
ZIPALIGN="${ZIPALIGN_BIN:-$(command -v zipalign || true)}"
AAPT2="${AAPT2_BIN:-$(command -v aapt2 || true)}"
if [ -n "${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}" ]; then
  SDK_ROOT="${ANDROID_HOME:-$ANDROID_SDK_ROOT}"
  [ -z "$APKSIGNER" ] && APKSIGNER="$(find "$SDK_ROOT/build-tools" -maxdepth 2 -name apksigner 2>/dev/null | sort -V | tail -n 1 || true)"
  [ -z "$ZIPALIGN" ] && ZIPALIGN="$(find "$SDK_ROOT/build-tools" -maxdepth 2 -name zipalign 2>/dev/null | sort -V | tail -n 1 || true)"
  [ -z "$AAPT2" ] && AAPT2="$(find "$SDK_ROOT/build-tools" -maxdepth 2 -name aapt2 2>/dev/null | sort -V | tail -n 1 || true)"
fi

if [ -z "$APKSIGNER" ] || [ ! -x "$APKSIGNER" ]; then
  echo "ERROR: apksigner not found. Install Android SDK build-tools and set ANDROID_HOME." >&2
  exit 1
fi

mkdir -p "$OUT_DIR"

if [ -f "$INPUT_APK" ]; then
  WORK_APK="$INPUT_APK"
  if [ -n "$ZIPALIGN" ] && ! "$ZIPALIGN" -c -P 16 4 "$INPUT_APK" >/dev/null 2>&1; then
    TEMP_ALIGNED="$(mktemp /tmp/asaka-twa-v8-aligned-XXXXXX.apk)"
    "$ZIPALIGN" -f -p -P 16 4 "$INPUT_APK" "$TEMP_ALIGNED"
    WORK_APK="$TEMP_ALIGNED"
  fi

  "$APKSIGNER" sign \
    --ks "$KEYSTORE_PATH" \
    --ks-key-alias "$KEY_ALIAS" \
    --ks-pass "env:ANDROID_KEYSTORE_PASSWORD" \
    --key-pass "pass:$KEY_PASSWORD" \
    --v1-signing-enabled true \
    --v2-signing-enabled true \
    --v3-signing-enabled true \
    --out "$OUTPUT_APK" \
    "$WORK_APK"

  VERIFY_OUT="$("$APKSIGNER" verify --verbose --print-certs "$OUTPUT_APK")"
  ACTUAL_SHA256="$(printf '%s\n' "$VERIFY_OUT" | awk '/Signer #1 certificate SHA-256 digest:/ {print tolower($NF)}' | head -n 1)"
  if [ "$ACTUAL_SHA256" != "$PINNED_SHA256" ]; then
    rm -f "$OUTPUT_APK"
    echo "ERROR: APK signing certificate mismatch! Expected $PINNED_SHA256, got ${ACTUAL_SHA256:-none}." >&2
    exit 2
  fi

  if [ -n "$AAPT2" ] && [ -x "$AAPT2" ]; then
    BADGING="$("$AAPT2" dump badging "$OUTPUT_APK")"
    echo "$BADGING" | grep -q "name='$EXPECTED_PACKAGE'"
    echo "$BADGING" | grep -q "versionCode='$EXPECTED_VERSION_CODE'"
    echo "$BADGING" | grep -q "versionName='$EXPECTED_VERSION_NAME'"
  fi
  echo "OK: Signed & verified APK: $OUTPUT_APK"
else
  echo "WARN: Unsigned APK not found at $INPUT_APK (skipping APK signing)." >&2
fi

if [ -f "$INPUT_AAB" ]; then
  cp "$INPUT_AAB" "$OUTPUT_AAB"
  jarsigner -verbose -sigalg SHA256withRSA -digestalg SHA-256 \
    -keystore "$KEYSTORE_PATH" \
    -storepass:env ANDROID_KEYSTORE_PASSWORD \
    -keypass "$KEY_PASSWORD" \
    "$OUTPUT_AAB" "$KEY_ALIAS" >/dev/null

  jarsigner -verify -strict "$OUTPUT_AAB" >/dev/null
  AAB_CERT_SHA256="$(keytool -printcert -jarfile "$OUTPUT_AAB" | awk '/SHA256:/ {gsub(/:/,"",$2); print tolower($2); exit}')"
  if [ "$AAB_CERT_SHA256" != "$PINNED_SHA256" ]; then
    rm -f "$OUTPUT_AAB"
    echo "ERROR: AAB signing certificate mismatch! Expected $PINNED_SHA256, got ${AAB_CERT_SHA256:-none}." >&2
    exit 3
  fi
  echo "OK: Signed & verified AAB: $OUTPUT_AAB"
else
  echo "WARN: Unsigned AAB not found at $INPUT_AAB (skipping AAB signing)." >&2
fi

(
  cd "$OUT_DIR"
  TARGETS=()
  [ -f "$(basename "$OUTPUT_APK")" ] && TARGETS+=("$(basename "$OUTPUT_APK")")
  [ -f "$(basename "$OUTPUT_AAB")" ] && TARGETS+=("$(basename "$OUTPUT_AAB")")
  if [ "${#TARGETS[@]}" -eq 0 ]; then
    echo "ERROR: No APK or AAB artifacts were signed." >&2
    exit 4
  fi
  sha256sum "${TARGETS[@]}" > SHA256SUMS.txt
  cat SHA256SUMS.txt
)
