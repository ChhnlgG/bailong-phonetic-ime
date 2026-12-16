#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
R="$ROBOLECTRIC_HOME"
APK="$PWD/../build/Bailong-IPA-Android-0.2.3.apk"
CLASSES="$(cat ../build/last-build)/classes"
DST="$PWD/../build/integration"
mkdir -p "$DST/com/android/tools" build
cat > "$DST/com/android/tools/test_config.properties" <<EOF
android_merged_manifest=$PWD/android/AndroidManifest.xml
android_merged_resources=$PWD/android/res
android_merged_assets=$PWD/android/assets
android_resource_apk=$APK
android_custom_package=org.bailong.phonime
EOF
CP="$CLASSES:$(printf "%s:" "$R"/jars/*.jar)$ANDROID_HOME/platforms/android-35/android.jar"
java com.sun.tools.javac.Main -encoding UTF-8 -proc:none -cp "$CP" -d "$DST" tests/AndroidBoardTest.java tests/AndroidContext02Test.java tests/KeyboardRender.java tests/NarrowUi023Test.java tests/ImeSkin023Render.java
java -Xmx1600m -Djava.awt.headless=true -Drobolectric.offline=true -Drobolectric.dependency.dir="$R" -cp "$DST:$CP" org.junit.runner.JUnitCore org.bailong.phonime.AndroidBoardTest org.bailong.phonime.AndroidContext02Test org.bailong.phonime.KeyboardRender org.bailong.phonime.NarrowUi023Test org.bailong.phonime.ImeSkin023Render
