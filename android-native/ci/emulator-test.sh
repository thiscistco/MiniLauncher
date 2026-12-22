#!/usr/bin/env bash
set -euo pipefail
log=/tmp/minilauncher-android-test.log
# Stream progress so stalled tests can be diagnosed without screenshots. Bound
# execution so an unresponsive emulator does not occupy the whole job timeout.
if ! timeout --signal=TERM --kill-after=30s 720s gradle --no-daemon --console=plain :app:connectedDebugAndroidTest 2>&1 | tee "$log"; then
  echo "::error::Emulator test failed or exceeded the 12 minute limit. Recent test-runner events follow."
  timeout 20s adb logcat -d -s TestRunner:I '*:S' | tail -n 25 | while IFS= read -r line; do
    line=${line//'%'/'%25'}; line=${line//$'\r'/'%0D'}
    printf '::error::%s\n' "$line"
  done || true
  tail -n 15 "$log" | while IFS= read -r line; do
    line=${line//'%'/'%25'}; line=${line//$'\r'/'%0D'}
    printf '::error::%s\n' "$line"
  done
  while IFS= read -r report; do
    python3 -c 'import sys,xml.etree.ElementTree as E; r=E.parse(sys.argv[1]).getroot(); [print("::error::"+((e.text or e.get("message", ""))[:4000]).replace("%","%25").replace("\n","%0A").replace("\r","%0D")) for e in r.iter() if e.tag in ("failure","error")]' "$report"
  done < <(find app/build/outputs/androidTest-results -name '*.xml' 2>/dev/null || true)
  grep -Ei 'failed|failure|exception|error:|what went wrong|could not|caused by' "$log" | tail -n 8 | while IFS= read -r line; do
    line=${line//'%'/'%25'}; line=${line//$'\r'/'%0D'}
    printf '::error::%s\n' "$line"
  done
  exit 1
fi
