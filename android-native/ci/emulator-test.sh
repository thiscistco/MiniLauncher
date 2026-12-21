#!/usr/bin/env bash
set -euo pipefail
log=/tmp/minilauncher-android-test.log
if ! gradle --no-daemon :app:connectedDebugAndroidTest >"$log" 2>&1; then
  while IFS= read -r report; do
    python3 -c 'import sys,xml.etree.ElementTree as E; r=E.parse(sys.argv[1]).getroot(); [print("::error::"+((e.text or e.get("message", ""))[:4000]).replace("%","%25").replace("\n","%0A").replace("\r","%0D")) for e in r.iter() if e.tag in ("failure","error")]' "$report"
  done < <(find app/build/outputs/androidTest-results -name '*.xml' 2>/dev/null || true)
  grep -Ei 'failed|failure|exception|error:|what went wrong|could not|caused by' "$log" | tail -n 8 | while IFS= read -r line; do
    line=${line//'%'/'%25'}; line=${line//$'\r'/'%0D'}
    printf '::error::%s\n' "$line"
  done
  exit 1
fi
adb shell am start -n id.minilauncher/.MainActivity
sleep 3
mkdir -p output
adb shell screencap -p /sdcard/minilauncher.png
adb pull /sdcard/minilauncher.png output/minilauncher-emulator.png
