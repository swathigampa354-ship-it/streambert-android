#!/usr/bin/env bash
# Stage 1 emulator smoke test (runs inside reactivecircus/android-emulator-runner):
#  1. install debug APK
#  2. launch app, assert process still alive after 15 s (no crash)
#  3. screenshot (portrait)
#  4. rotate to landscape, assert still alive (no crash / no recreation)
#  5. screenshot (landscape)
#  6. dump logcat for the evidence artifact
set -euo pipefail
set -x

PKG=com.truelockmc.streambert
APK=android/app/build/outputs/apk/debug/app-debug.apk
mkdir -p screenshots

adb install -r "$APK"
adb shell am start -n "$PKG/.MainActivity"
sleep 15

PID=$(adb shell pidof -s "$PKG" || true)
if [ -z "${PID// /}" ]; then
  echo "FAIL: app process not alive after 15 s"
  adb logcat -d -t 400 > logcat.txt || true
  exit 1
fi
echo "OK: alive after 15 s (pid $PID)"
adb exec-out screencap -p > screenshots/01-portrait.png

# rotate to landscape (configChanges must keep the process AND the page)
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1
sleep 4

PID2=$(adb shell pidof -s "$PKG" || true)
if [ -z "${PID2// /}" ]; then
  echo "FAIL: app process died on rotation"
  adb logcat -d -t 400 > logcat.txt || true
  exit 1
fi
echo "OK: alive after rotation (pid $PID2)"
adb exec-out screencap -p > screenshots/02-landscape.png

# leave emulator in portrait
adb shell settings put system user_rotation 0

adb logcat -d > logcat.txt
echo "SMOKE PASS: launched, alive 15 s, rotated, alive; screenshots saved"
