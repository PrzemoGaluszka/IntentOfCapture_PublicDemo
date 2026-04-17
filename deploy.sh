#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"

export ANDROID_SDK_ROOT="/home/laser/Android/Sdk"
export ANDROID_HOME="$ANDROID_SDK_ROOT"

GRADLE="/home/laser/.gradle/wrapper/dists/gradle-9.3.1-bin/23ovyewtku6u96viwx3xl3oks/gradle-9.3.1/bin/gradle"
APK="$PROJECT_DIR/app/build/outputs/apk/debug/app-debug.apk"

echo "=== Building debug APK ==="
"$GRADLE" -p "$PROJECT_DIR" assembleDebug

echo ""
echo "=== Installing on device ==="
adb install -r "$APK"

echo ""
echo "=== Launching app ==="
adb shell am start -n lts.b2barchitecture.intentofcapture/.MainActivity

echo ""
echo "Done. Monitoring logcat (Ctrl+C to stop):"
adb logcat -s KnoxCaptureApp:* *:S
