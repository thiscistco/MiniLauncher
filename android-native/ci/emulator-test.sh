#!/usr/bin/env bash
set -euo pipefail
log=/tmp/minilauncher-android-test.log
# Assemble the same instrumented test APK, then run it with Android's test
# runner directly. This avoids a separate UTP engine download that can stall.
if ! timeout --signal=TERM --kill-after=30s 420s gradle --no-daemon --console=plain :app:assembleDebug :app:assembleDebugAndroidTest 2>&1 | tee "$log"; then
  python3 - "$log" <<'PYLOG'
import sys
with open(sys.argv[1], errors="replace") as file:
    text = "".join(file.readlines()[-60:])[-10000:]
print("::error::Android test APK build failed or timed out%0A" + text.replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A"))
PYLOG
  exit 1
fi
install_apk() {
  local apk="$1" output
  if ! output=$(timeout 90s adb install -r "$apk" 2>&1); then
    printf '::error::APK installation failed: %s — %s\n' "$apk" "${output//$'\n'/'%0A'}"
    echo "::error::Available APKs: $(find app/build/outputs/apk -type f -name '*.apk' | tr '\n' ' ')"
    exit 1
  fi
  echo "$output"
}
install_apk app/build/outputs/apk/debug/app-debug.apk
install_apk app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
result=/tmp/minilauncher-instrumentation.log
if ! timeout --signal=TERM --kill-after=30s 420s adb shell am instrument -w id.minilauncher.test/androidx.test.runner.AndroidJUnitRunner 2>&1 | tee "$result"; then
  echo "::error::Android instrumentation command failed or timed out"
  exit 1
fi
# adb can return zero even if JUnit reports failures or the runner aborts.
python3 - "$result" <<'PYRESULT'
import re, sys
with open(sys.argv[1], errors="replace") as file:
    text = file.read().replace("\r", "")
match = re.search(r"\bOK \((\d+) tests?\)", text)
code = re.search(r"INSTRUMENTATION_CODE:\s*(-?\d+)", text)
if not match or int(match.group(1)) == 0 or re.search(r"FAILURES!!!|INSTRUMENTATION_FAILED|Process crashed|shortMsg=", text) or (code and int(code.group(1)) != -1):
    excerpt = text[-12000:].replace("%", "%25").replace("\n", "%0A")
    print("::error::Instrumented tests did not complete successfully%0A" + excerpt)
    sys.exit(1)
print("Instrumented tests passed: " + match.group(1))
PYRESULT
