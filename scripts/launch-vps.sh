#!/usr/bin/env bash
# Настройка окружения и запуск тестов в отдельных терминалах VPS.
set -euo pipefail

PROJECT=/opt/ui-automation-project
ANDROID_HOME=/opt/android-sdk
ANDROID_SDK_ROOT=/opt/android-sdk
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$ANDROID_HOME/cmdline-tools/latest/bin:/usr/local/bin:/usr/bin:/bin"
export PROJECT ANDROID_HOME ANDROID_SDK_ROOT JAVA_HOME PATH

usage() {
  echo "Использование: bash scripts/launch-vps.sh {check|emulator|appium|web-test|mobile-test|run-web|run-mobile|status}"
}

start_emulator() {
  if ! adb -s emulator-5554 get-state >/dev/null 2>&1; then
    nohup emulator -avd Wikipedia_API_35 -no-window -no-audio -no-boot-anim -no-snapshot -gpu swiftshader -memory 4096 -cores 4 -port 5554 >/tmp/wikipedia-emulator.log 2>&1 </dev/null &
    echo "Эмулятор запускается; ожидаю полной загрузки Android…"
  fi
  adb -s emulator-5554 wait-for-device
  for _ in $(seq 1 120); do
    if [ "$(adb -s emulator-5554 shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; then break; fi
    sleep 2
  done
  if [ "$(adb -s emulator-5554 shell getprop sys.boot_completed | tr -d '\r')" != "1" ]; then
    echo "Android не завершил загрузку; проверь /tmp/wikipedia-emulator.log" >&2
    return 1
  fi
  adb -s emulator-5554 devices -l
  adb -s emulator-5554 shell dumpsys package org.wikipedia | grep -E 'versionName=|versionCode=' | head -n 2
  adb -s emulator-5554 shell monkey -p org.wikipedia 1 >/dev/null 2>&1 || true
}

case "${1:-}" in
  check)
    echo "=== Ресурсы и KVM VPS ==="
    . /etc/os-release; printf 'ОС: %s\n' "$PRETTY_NAME"
    printf 'CPU: %s vCPU\n' "$(nproc)"
    awk '/MemTotal/ {printf "RAM: %.1f GiB\n", $2/1048576}' /proc/meminfo
    df -h / | awk 'NR==2 {printf "Корневой диск: %s общий, %s свободно\n", $2, $4}'
    test -c /dev/kvm && echo 'KVM: доступен' || { echo 'KVM: недоступен'; exit 1; }
    echo "Java: $(java -version 2>&1 | head -n 1)"
    echo "Maven: $(mvn -version | head -n 1)"
    echo "Node: $(node --version)"
    appium driver list --installed
    ;;
  emulator)
    start_emulator
    ;;
  appium)
    if ! adb -s emulator-5554 get-state >/dev/null 2>&1; then
      echo 'Сначала выполните bash scripts/launch-vps.sh emulator в отдельном окне.' >&2; exit 1
    fi
    echo 'Appium слушает только localhost:4723; публичный порт не открывается.'
    appium --address 127.0.0.1 --port 4723 --log-level info --log-timestamp
    ;;
  web-test)
    cd "$PROJECT"
    mvn -B test
    ;;
  mobile-test)
    cd "$PROJECT"
    mvn -B -Pmobile test -Dandroid.device.name=emulator-5554 -Dandroid.udid=emulator-5554
    ;;
  run-web)
    cd "$PROJECT"
    mvn -B test
    ;;
  run-mobile)
    cd "$PROJECT"
    mvn -B -Pmobile test -Dandroid.device.name=emulator-5554 -Dandroid.udid=emulator-5554
    ;;
  status)
    echo '=== эмулятор ==='
    adb devices -l || true
    echo '=== Appium (только localhost) ==='
    curl -fsS http://127.0.0.1:4723/status || true
    echo
    echo '=== результаты ==='
    if [ -f "$PROJECT/target/surefire-reports/TEST-TestSuite.xml" ]; then
      python3 -c 'import xml.etree.ElementTree as E,sys; r=E.parse(sys.argv[1]).getroot(); print("тесты: {tests}; ошибок: {errors}; упало: {failures}; пропущено: {skipped}".format(**r.attrib))' "$PROJECT/target/surefire-reports/TEST-TestSuite.xml"
    fi
    ;;
  *) usage; exit 2 ;;
esac
