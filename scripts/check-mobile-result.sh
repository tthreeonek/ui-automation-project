#!/usr/bin/env bash
set -euo pipefail
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
export JAVA_HOME="${JAVA_HOME:-$(dirname "$(dirname "$(readlink -f "$(command -v java)")")")}"
cd "$(dirname "$(readlink -f "$0")")/.."
if [ ! -f target/surefire-reports/TEST-TestSuite.xml ]; then
  echo 'Не найден отчёт TestNG; сначала выполните мобильный тест.' >&2
  exit 1
fi
python3 - <<'PY'
import xml.etree.ElementTree as ET
root = ET.parse('target/surefire-reports/TEST-TestSuite.xml').getroot()
print('Android TestNG: тестов={tests}, ошибок={errors}, падений={failures}, пропущено={skipped}'.format(**root.attrib))
if int(root.attrib['errors']) or int(root.attrib['failures']) or int(root.attrib['skipped']):
    raise SystemExit(1)
if len(root.findall('testcase')) != 4:
    raise SystemExit('Ожидалось 4 мобильных теста.')
for case in root.findall('testcase'):
    if case.find('failure') is not None or case.find('error') is not None or case.find('skipped') is not None:
        raise SystemExit(f"Тест завершился с ошибкой: {case.attrib.get('name')}")
PY
