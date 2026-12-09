#!/usr/bin/env bash
set -euo pipefail
mkdir -p build/adaptive-ui
pkg=io.github.devalisina.wordpixel
trap 'adb shell wm size reset; adb shell wm density reset; adb shell settings put system font_scale 1.0' EXIT
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell settings put secure show_ime_with_hard_keyboard 1
adb shell wm density 160
run() {
  local size="$1" scale="$2" lang="$3" density="$4" placement="$5" keyboard="$6"
  adb shell am force-stop "$pkg"
  adb shell wm size "$size"
  adb shell settings put system font_scale "$scale"
  sleep 2
  local report="build/adaptive-ui/${size}-${scale}-${lang}-${density}.txt"
  adb shell am instrument -w -e language "$lang" -e density "$density" -e placement "$placement" -e keyboard "$keyboard" "$pkg.test/androidx.test.runner.AndroidJUnitRunner" | tee "$report"
  grep -Eq 'OK \([1-9][0-9]* tests?\)' "$report"
}
run 320x568 1.0 en COMPACT AUTO false
run 360x640 1.3 fa STANDARD BOTTOM true
run 412x892 2.0 en LARGE TOP false
run 640x360 1.0 en STANDARD AUTO true
run 800x1280 1.3 fa LARGE TOP false
run 840x900 1.0 en STANDARD AUTO false
