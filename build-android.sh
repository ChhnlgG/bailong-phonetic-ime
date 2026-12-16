#!/usr/bin/env bash
set -euo pipefail
# Linux + JDK 17/21 + Android SDK Platform 35 and Build Tools 35.0.0.
# A fresh, local testing key is created if none exists. Do not distribute it.
ROOT="$(cd "$(dirname "$0")" && pwd)"
PLATFORM="$ANDROID_HOME/platforms/android-35/android.jar"
BT="$ANDROID_HOME/build-tools/35.0.0"
export PATH="$BT:$PATH"
OUT="$ROOT/../build"
mkdir -p "$OUT"
TEMP="$(mktemp -d "$OUT/apk-XXXXXXXX")"
mkdir -p "$TEMP/classes" "$TEMP/dex"
cd "$ROOT/android"
aapt2 compile --dir res -o "$TEMP/resources.zip"
aapt2 link -o "$TEMP/base.apk" -I "$PLATFORM" --manifest AndroidManifest.xml -A assets --min-sdk-version 24 --target-sdk-version 35 "$TEMP/resources.zip"
java com.sun.tools.javac.Main -source 8 -target 8 -encoding UTF-8 -bootclasspath "$PLATFORM:$BT/core-lambda-stubs.jar" -d "$TEMP/classes" $(find src -name '*.java')
(cd "$TEMP/classes" && zip -q -r "$TEMP/classes.jar" .)
d8 --lib "$PLATFORM" --min-api 24 --output "$TEMP/dex" "$TEMP/classes.jar"
(cd "$TEMP/dex" && zip -q -u "$TEMP/base.apk" classes.dex)
zipalign -p -f 4 "$TEMP/base.apk" "$TEMP/aligned.apk"
SIGN_DIR="$OUT"
if [[ -n "${BAILONG_SIGN_DIR:-}" ]]; then
    SIGN_DIR="$BAILONG_SIGN_DIR"
    [[ -s "$SIGN_DIR/phonime-testing.p12" && -s "$SIGN_DIR/phonime-testing.pass" ]] || { echo "Legacy signing material missing; stop rather than silently breaking updates."; exit 1; }
fi
KEY="$SIGN_DIR/phonime-testing.p12"
if [[ ! -f "$KEY" ]]; then
    umask 077
    openssl rand -hex 24 >"$OUT/phonime-testing.pass"
    keytool -genkeypair -keyalg RSA -keysize 3072 -validity 3650 -keystore "$KEY" \
      -storetype PKCS12 -storepass:file "$OUT/phonime-testing.pass" -alias bailong \
      -dname 'CN=Bailong Phonetic Local Test'
fi
APK="$OUT/Bailong-IPA-Android-0.2.3.apk"
apksigner sign --ks "$KEY" --ks-key-alias bailong --ks-pass "file:$SIGN_DIR/phonime-testing.pass" --out "$APK" "$TEMP/aligned.apk"
apksigner verify --verbose --print-certs "$APK"
zipalign -c -p 4 "$APK"
aapt dump badging "$APK" | grep -E "package:|sdkVersion|targetSdkVersion|launchable-activity|application-label|uses-permission|ime"
printf '%s\n' "$TEMP" > "$OUT/last-build"
printf 'APK: %s\n' "$APK"
