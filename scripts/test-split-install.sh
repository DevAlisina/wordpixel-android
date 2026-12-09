#!/usr/bin/env bash
set -euo pipefail
pkg=io.github.devalisina.wordpixel
mkdir -p build/split-smoke
trap 'adb logcat -d > build/split-smoke/logcat.txt || true; adb shell dumpsys package "$pkg" > build/split-smoke/package.txt || true' EXIT
launch() {
  adb shell am force-stop "$pkg"
  adb shell am start -W -n "$pkg/.MainActivity" | tee -a build/split-smoke/launch.txt
  sleep 3
  adb shell dumpsys activity activities > build/split-smoke/activities.txt
  grep -E 'mResumedActivity|topResumedActivity' build/split-smoke/activities.txt | grep -F "$pkg"
}
apk=$(find dist -maxdepth 1 -name 'WordPixel-*.apk' -print -quit)
test -n "$apk"
adb install -r "$apk"
launch
adb install-multiple -r dist/wp-base.apk dist/wp-editor.apk
adb shell pm path "$pkg" | tee build/split-smoke/paths.txt
grep -F 'split_editor.apk' build/split-smoke/paths.txt
launch
# Verify PackageManager stores the exact signed components that the delta reader will use.
base=$(sed -n 's/^package:\(.*\/base\.apk\)\r*$/\1/p' build/split-smoke/paths.txt | tr -d '\r' | head -1)
editor=$(sed -n 's/^package:\(.*\/split_editor\.apk\)\r*$/\1/p' build/split-smoke/paths.txt | tr -d '\r' | head -1)
adb pull "$base" build/split-smoke/base.apk
adb pull "$editor" build/split-smoke/editor.apk
cmp dist/wp-base.apk build/split-smoke/base.apk
cmp dist/wp-editor.apk build/split-smoke/editor.apk
rm build/split-smoke/base.apk build/split-smoke/editor.apk
adb install -r "$apk"
launch
