# UI-автотесты Wikipedia: Selenium + Appium

Учебный проект автоматизации UI-тестов публичной англоязычной Wikipedia:

- **веб-часть** — Selenium WebDriver + TestNG + Page Object Model, запуск в Google Chrome;
- **мобильная часть** — Appium Java Client + UiAutomator2 + TestNG для официального Android-приложения Wikipedia (`org.wikipedia`).

Проект собирается Maven, использует Java 17 (проверено на JDK 21), явные ожидания `WebDriverWait`, `DataProvider` и отдельные TestNG-наборы для веба и Android. Все исходники, скрипты и примеры отчётов находятся в репозитории и сохранены локально на компьютере.

## Покрытие тестами

### Веб-тесты — 5 методов, 6 запусков TestNG

| № | Метод | Что проверяет |
|---|---|---|
| 1 | `homePageDisplaysMainElements` | Главная страница `Main_Page`: заголовок документа содержит `Wikipedia`, отображается поле поиска, виден блок проектов Wikimedia `#sister-projects-list`. |
| 2 | `searchFieldAcceptsAndClearsText` | Поле поиска принимает строку `Selenium (software)` и очищается до пустого значения. Учитывается, что скрипты Wikipedia перерисовывают поле поиска, поэтому элемент ищется заново. |
| 3 | `searchOpensExpectedArticle` (`DataProvider` `searchQueries`) | Два набора данных: `Selenium (software)` → статья `Selenium (software)` с URL `Selenium_(software)`; `Appium` → статья `Appium`. Проверяются заголовок статьи и URL. |
| 4 | `seleniumArticleHasContentsAndHistorySection` | Статья `Selenium (software)`: заголовок, актуальное оглавление Vector (`#vector-toc`), раздел `History` после прокрутки в область просмотра. |
| 5 | `mainMenuOpensContentsPage` | Пункт `Contents` в главном меню открывает страницу `Wikipedia:Contents`: проверяются заголовок и URL. |

Реализация веб-части:

- Page Object-классы `MainPage` и `ArticlePage` в `src/test/java/ru/t31k/automation/web/pages/` — локаторы и действия с элементами вынесены из тестов;
- `BaseWebTest` создаёт новый экземпляр Chrome перед каждым тестом и закрывает его после теста;
- явные ожидания `WebDriverWait` (15 секунд), неявное ожидание отключено (`implicitlyWait = 0`), `Thread.sleep` не используется;
- ChromeDriver подбирается автоматически библиотекой WebDriverManager 6.2.0;
- поиск параметризован через TestNG `@DataProvider`.

### Android-тесты — 4 сценария

| № | Метод | Что проверяет |
|---|---|---|
| 1 | `mainScreenIsDisplayed` | Приложение открывает главный экран, отображается нижняя вкладка `Home` (`nav_tab_home`). |
| 2 | `searchFieldIsAvailable` | Вкладка `Search` (`nav_tab_search`) отображает карточку поиска (`search_card`); нажатие на неё открывает поле ввода `org.wikipedia:id/search_src_text`. |
| 3 | `searchReturnsExpectedArticle` | Поиск `Selenium (software)` возвращает результат с `Selenium`, после открытия результата заголовок статьи содержит `Selenium`. |
| 4 | `articleCanBeScrolledToHistory` | Статья `Selenium (software)` открывается, прокручивается до раздела `History`, раздел становится видимым. |

Реализация мобильной части:

- Page Object `WikipediaAndroidPage` содержит локаторы (`id`, `accessibilityId`, `androidUIAutomator`, `xpath`) и методы работы с главным экраном, поиском и статьёй;
- `BaseAndroidTest` настраивает capabilities Appium и создаёт одну сессию на класс, закрывая её в `@AfterClass`; перед каждым сценарием `@BeforeMethod` перезапускает Wikipedia и возвращает её на главный экран;
- явные ожидания `WebDriverWait` (30 секунд), неявное ожидание отключено;
- Перед каждым сценарием приложение явно останавливается и запускается заново средствами Appium, возвращаясь к сохранённому главному экрану; всплывающий диалог закрывается при наличии.
- порядок выполнения сценариев задан в `src/test/resources/testng-mobile.xml`.

## Требования к окружению

| Компонент | Требование | Проверенные версии |
|---|---|---|
| JDK | 17 или выше | Temurin 21.0.12.1 (Windows 11), OpenJDK 21.0.13.1 (Ubuntu VPS) |
| Maven | 3.9+ | 3.9.9 (Windows 11), 3.9.12 (Ubuntu VPS) |
| Google Chrome | актуальная стабильная версия | 159.0.8154.59 (Windows 11), 159.0.8154.107 (Ubuntu VPS) |
| ChromeDriver | подбирается WebDriverManager | 159.0.8154.107 |
| Node.js | 20+ | 22.22.1 |
| Appium Server | Appium 2 | 2.19.0 |
| Драйвер Appium | `uiautomator2` | 4.2.9 |
| Android SDK | platform-tools, emulator, API 35, build-tools 35.0.0, образ `system-images;android-35;google_apis;x86_64` | Android 15 (API 35), x86_64 |
| Эмулятор / устройство | Android-эмулятор или реальное устройство | AVD `Wikipedia_API_35`, устройство `emulator-5554` |
| APK Wikipedia | официальная сборка | `org.wikipedia`, versionName `r/50619-r-2026-11-18`, versionCode `50619` |
| Сеть | доступ к `https://en.wikipedia.org` | для локальной сети без доступа к Wikipedia предусмотрен параметр `web.proxy` |

Проверенные операционные системы: **Windows 11** (локальный запуск веб-тестов через SOCKS5-туннель к VPS) и **Ubuntu 26.04 LTS** (VPS с Chrome, Android SDK, эмулятором и Appium).

## Быстрый старт

```bash
git clone https://github.com/tthreeonek/ui-automation-project.git
cd ui-automation-project

# Веб-тесты (нужны JDK 17+, Maven и Google Chrome)
mvn test

# Мобильные тесты (после настройки эмулятора и Appium — см. раздел ниже)
mvn -Pmobile test \
  -Dappium.url=http://127.0.0.1:4723 \
  -Dandroid.device.name=emulator-5554 \
  -Dandroid.udid=emulator-5554 \
  -Dandroid.system.port=8200
```

`mvn test` запускает TestNG-набор `src/test/resources/testng-web.xml` (6 запусков), `mvn -Pmobile test` — набор `src/test/resources/testng-mobile.xml` (4 сценария). Оба набора также можно запустить из IDE как TestNG XML suite.

## Веб-тесты: запуск и параметры

### Подготовка

1. Установите JDK 17+ и Maven 3.9+.
2. Установите Google Chrome. На Ubuntu:
   ```bash
   curl -fsSL -o /tmp/google-chrome-stable_current_amd64.deb \
     https://dl.google.com/linux/direct/google-chrome-stable_current_amd64.deb
   sudo apt-get update
   sudo apt-get install -y /tmp/google-chrome-stable_current_amd64.deb
   ```
3. Убедитесь, что компьютер имеет доступ к `https://en.wikipedia.org`. При необходимости используйте прокси или SSH SOCKS5-туннель (см. ниже).

ChromeDriver отдельно скачивать не нужно: WebDriverManager определяет версию установленного Chrome и загружает подходящий драйвер.

### Команды

```bash
# По умолчанию Chrome запускается в headless-режиме
mvn -B test

# С видимым окном Chrome
mvn -B test -Dweb.headless=false

# Другой базовый адрес сайта
mvn -B test -Dweb.base.url=https://en.wikipedia.org

# Необязательный прокси для Chrome (в PowerShell URL заключается в кавычки)
mvn -B test "-Dweb.proxy=socks5://127.0.0.1:1080"
```

Параметры веб-тестов:

| Параметр Maven | По умолчанию | Назначение |
|---|---|---|
| `web.base.url` | `https://en.wikipedia.org` | Базовый URL сайта |
| `web.headless` | `true` | `true` — headless Chrome, `false` — видимое окно |
| `web.proxy` | пусто | Необязательный прокси для Chrome, например `socks5://127.0.0.1:1080` |

Если провайдер или локальная сеть блокирует Wikipedia, можно поднять SOCKS5-туннель через VPS и передать его Chrome:

```bash
ssh -N -D 127.0.0.1:1080 -i ~/.ssh/homework_vps_ed25519 root@109.107.181.197
# в другом терминале:
mvn -B test "-Dweb.proxy=socks5://127.0.0.1:1080"
```

На VPS прокси не требуется — Wikipedia доступна напрямую.

## Android-тесты: настройка окружения и Appium

Ниже приведена пошаговая настройка на Ubuntu (проверено на Ubuntu 26.04 LTS). Для запуска на другом компьютере замените пути на свои.

### 1. JDK, Maven, Node.js и Android SDK

Установите JDK 21, Maven, Node.js 20+ и Android SDK Command-line Tools. Для Ubuntu VPS, где используются готовые скрипты проекта, применяются пути `/opt/android-sdk` и `/usr/lib/jvm/java-21-openjdk-amd64`:

```bash
export ANDROID_HOME=/opt/android-sdk
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
```

Установите пакеты SDK и примите лицензии:

```bash
sdkmanager --licenses
sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0" "emulator" "system-images;android-35;google_apis;x86_64"
```

Проверьте доступность KVM:

```bash
ls -l /dev/kvm
```

### 2. Эмулятор Android

Создайте AVD и запустите его (пример для headless-режима VPS):

```bash
avdmanager create avd -n Wikipedia_API_35 \
  -k "system-images;android-35;google_apis;x86_64" -d pixel_6

emulator -avd Wikipedia_API_35 \
  -no-window -no-audio -no-boot-anim -no-snapshot \
  -gpu swiftshader -memory 4096 -cores 4 -port 5554 &

adb wait-for-device
adb -s emulator-5554 shell getprop sys.boot_completed
# ожидается 1

adb devices -l
# ожидается строка: emulator-5554  device
```

Эмулятор запускается без графического окна, но остаётся полноценным Android-эмулятором. При запуске от `root` используются `-no-snapshot` и `-no-window`; для обычного пользователя достаточно добавить его в группу `kvm`.

### 3. APK Wikipedia

Скачайте APK официальной сборки:

- F-Droid: https://f-droid.org/packages/org.wikipedia/ (кнопка «Скачать APK»);
- релизы Wikimedia: https://github.com/wikimedia/apps-android-wikipedia/releases.

Проверенная версия — `org.wikipedia` 50619 (`versionName=r/50619-r-2026-11-18`). Установите APK и проверьте пакет:

```bash
adb -s emulator-5554 install -r /путь/к/org.wikipedia_50619.apk
adb -s emulator-5554 shell pm list packages org.wikipedia
adb -s emulator-5554 shell dumpsys package org.wikipedia | grep -E 'versionName=|versionCode='
```

APK устанавливается на эмулятор/устройство, а не в проект. При первом запуске приложения завершите onboarding вручную и откройте главный экран. Тесты используют `noReset=true`, поэтому после этого состояние приложения сохраняется между запусками.

### 4. Appium Server и драйвер UiAutomator2

```bash
npm install --global appium@2
appium driver install uiautomator2@4.2.9
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export ANDROID_HOME=/opt/android-sdk
export ANDROID_SDK_ROOT="$ANDROID_HOME"
appium driver doctor uiautomator2
```

Запустите Appium только на localhost (порт 4723 не открывается во внешнюю сеть):

```bash
appium --address 127.0.0.1 --port 4723
```

В другом терминале проверьте готовность сервера:

```bash
curl -fsS http://127.0.0.1:4723/status
```

### 5. Запуск мобильных тестов

Убедитесь, что эмулятор загружен (`adb devices` показывает `emulator-5554 device`), а Appium слушает `127.0.0.1:4723`. Из корня проекта:

```bash
mvn -B -Pmobile test \
  -Dappium.url=http://127.0.0.1:4723 \
  -Dandroid.device.name=emulator-5554 \
  -Dandroid.udid=emulator-5554 \
  -Dandroid.system.port=8200
```

Параметры мобильного запуска:

| Параметр Maven | По умолчанию | Назначение |
|---|---|---|
| `appium.url` | `http://127.0.0.1:4723` | Адрес Appium Server |
| `android.device.name` | `Android Emulator` | `deviceName` в capabilities (в скриптах VPS передаётся `emulator-5554`) |
| `android.udid` | `emulator-5554` | Идентификатор устройства/эмулятора для `adb` и Appium |
| `android.system.port` | `8200` | Порт UiAutomator2-сервера на устройстве |
| `android.app.package` | `org.wikipedia` | Пакет тестируемого приложения |
| `android.app.activity` | `org.wikipedia.main.MainActivity` | Activity запуска |

Используемые capabilities (`BaseAndroidTest`): `platformName=Android`, `automationName=UiAutomator2`, `deviceName`, `udid`, `appPackage=org.wikipedia`, `appActivity=org.wikipedia.main.MainActivity`, `noReset=true`, `newCommandTimeout=120`, `uiautomator2ServerLaunchTimeout=120`, `uiautomator2ServerInstallTimeout=120`, `systemPort=8200`.

Если запускаете Maven на локальном компьютере, а Appium и эмулятор находятся на VPS, пробросьте порт Appium через SSH-туннель:

```bash
ssh -N -L 4723:127.0.0.1:4723 -i ~/.ssh/homework_vps_ed25519 root@109.107.181.197
mvn -B -Pmobile test -Dappium.url=http://127.0.0.1:4723 -Dandroid.udid=emulator-5554
```

### 6. Запуск через готовые скрипты VPS

В репозитории есть скрипты для работы со стендом VPS `root@109.107.181.197` (ключ `~/.ssh/homework_vps_ed25519`):

- `scripts/upload-project.ps1` — упаковывает исходники (`pom.xml`, `README.md`, `.gitignore`, `src`, `scripts`), очищает старый каталог `src` на VPS и распаковывает проект в `/opt/ui-automation-project`;
- `scripts/run-mobile-vps.ps1` — по SSH перезапускает приложение на эмуляторе, запускает `mvn -B -Pmobile test`, скачивает XML-отчёт Surefire, проверяет, что найдено ровно 4 теста и нет падений, ошибок и пропусков, затем сохраняет отчёт в `target/surefire-reports/TEST-TestSuite-android.xml`. Параметры: `-HostAddress` (по умолчанию `109.107.181.197`), `-UserName` (по умолчанию `root`);
- `scripts/launch-vps.sh` — команды на VPS: `check`, `emulator`, `appium`, `web-test`, `mobile-test`, `run-web`, `run-mobile`, `status`;
- `scripts/check-mobile-result.sh` — проверка XML-отчёта мобильных тестов на VPS.

Пример запуска мобильных тестов с локального Windows:

```powershell
cd C:\Users\t31k\Projects\ui-automation-project
.\scripts\upload-project.ps1
.\scripts\run-mobile-vps.ps1
```

## Проверенное окружение и результаты

Все запуски выполнены 16.12.2026; исходные XML-отчёты и сводки сохранены в каталоге [`reports/`](reports/).

| Набор | Окружение | Команда | Результат |
|---|---|---|---|
| Веб, Windows 11 | Chrome 159.0.8154.59, ChromeDriver 159.0.8154.107, JDK 21.0.12.1, Maven 3.9.9, headless, SOCKS5-туннель к VPS | `mvn -B clean test "-Dweb.proxy=socks5://127.0.0.1:1080"` | **6 из 6 пройдено**, 0 ошибок, 0 пропусков, 13.94 с |
| Веб, Ubuntu VPS | Chrome 159.0.8154.107, ChromeDriver 159.0.8154.107, OpenJDK 21.0.13.1, Maven 3.9.12, headless | `mvn -B clean test` | **6 из 6 пройдено**, 0 ошибок, 0 пропусков, 25.31 с |
| Android, Ubuntu VPS | `emulator-5554`, AVD `Wikipedia_API_35` (Android 15 / API 35, x86_64), `org.wikipedia` 50619, Appium 2.19.0, UiAutomator2 4.2.9, Node.js 22.22.1, OpenJDK 21.0.13.1, Maven 3.9.12 | `mvn -B -Pmobile test -Dandroid.device.name=emulator-5554 -Dandroid.udid=emulator-5554` | **4 из 4 пройдено**, 0 ошибок, 0 пропусков, 84.95 с |

## Итоговый отчёт

Полный отчёт по проекту содержит диаграмму архитектуры, описание веб- и Android-сценариев, Page Object-классов и явных ожиданий, пошаговую настройку Android SDK, эмулятора, APK и Appium, результаты всех запусков и экраны выполнения:

- [`docs/ui-automation-report.docx`](docs/ui-automation-report.docx) — редактируемая версия в Word;
- [`docs/ui-automation-report.pdf`](docs/ui-automation-report.pdf) — PDF-версия для просмотра и сдачи;
- [`docs/architecture.png`](docs/architecture.png) — схема архитектуры проекта;
- [`docs/screenshots/`](docs/screenshots/) — исходные снимки экрана: выполнение веб- и Android-тестов, экраны приложения Wikipedia на эмуляторе Android 15.

## Примеры отчётов

После каждого запуска Maven формирует отчёты Surefire/TestNG в `target/surefire-reports/`:

- `TEST-TestSuite.xml` — машиночитаемый XML-отчёт;
- `index.html`, `emailable-report.html`, `TestSuite.txt` — HTML и текстовая сводка;
- `testng-results.xml` — результаты TestNG.

Примеры реальных отчётов проекта:

| Файл | Что содержит |
|---|---|
| [`reports/web-windows-summary.txt`](reports/web-windows-summary.txt) | Сводка запуска веб-тестов на Windows 11: 6 проверок, 0 ошибок; фрагмент вывода Maven |
| [`reports/web-windows-testng-results.xml`](reports/web-windows-testng-results.xml) | Полный Surefire XML веб-тестов с Windows 11 |
| [`reports/web-ubuntu-vps-summary.txt`](reports/web-ubuntu-vps-summary.txt) | Сводка запуска веб-тестов на Ubuntu VPS: 6 проверок, 0 ошибок |
| [`reports/web-ubuntu-vps-testng-results.xml`](reports/web-ubuntu-vps-testng-results.xml) | Полный Surefire XML веб-тестов с Ubuntu VPS |
| [`reports/mobile-ubuntu-vps-summary.txt`](reports/mobile-ubuntu-vps-summary.txt) | Сводка запуска Android-тестов на VPS: 4 сценария, 0 ошибок |
| [`reports/mobile-ubuntu-vps-testng-results.xml`](reports/mobile-ubuntu-vps-testng-results.xml) | Полный Surefire XML Android-тестов с эмулятора `emulator-5554` |

Пример итоговых строк веб-запуска (Ubuntu VPS):

```text
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 25.31 s -- in TestSuite
[INFO] BUILD SUCCESS
```

Пример итоговых строк Android-запуска (Ubuntu VPS):

```text
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 84.95 s -- in TestSuite
[INFO] BUILD SUCCESS
```

## Структура проекта

```text
ui-automation-project/
├── docs/
│   ├── architecture.png                  # Схема архитектуры проекта
│   ├── screenshots/                      # Исходные скриншоты для отчёта
│   ├── ui-automation-report.docx         # Итоговый отчёт в Word
│   └── ui-automation-report.pdf          # Итоговый отчёт в PDF
├── reports/                              # Примеры реальных отчётов Surefire/TestNG
├── scripts/
│   ├── check-mobile-result.sh            # Проверка XML-отчёта на VPS
│   ├── launch-vps.sh                     # Команды запуска окружения и тестов на VPS
│   ├── run-mobile-vps.ps1                # Запуск мобильных тестов с Windows через SSH
│   └── upload-project.ps1                # Загрузка исходников на VPS
├── src/test/java/ru/t31k/automation/
│   ├── config/TestConfig.java            # Параметры запуска из системных свойств
│   ├── web/pages/MainPage.java           # Page Object главной страницы
│   ├── web/pages/ArticlePage.java        # Page Object статьи
│   ├── web/tests/BaseWebTest.java        # Инициализация/закрытие Chrome
│   ├── web/tests/WikipediaWebTest.java   # 5 веб-методов (6 запусков)
│   ├── mobile/pages/WikipediaAndroidPage.java  # Page Object Android-приложения
│   ├── mobile/tests/BaseAndroidTest.java # Capabilities Appium
│   └── mobile/tests/WikipediaAndroidTest.java  # 4 Android-сценария
├── src/test/resources/
│   ├── testng-web.xml                    # TestNG suite веб-тестов
│   └── testng-mobile.xml                 # TestNG suite Android-тестов
├── pom.xml                               # Зависимости, профили и свойства Maven
├── .gitignore
└── README.md
```

## Используемые библиотеки

| Библиотека / инструмент | Версия | Назначение |
|---|---|---|
| Selenium WebDriver (`selenium-java`) | 4.33.0 | Автоматизация Chrome, ожидания и поиск элементов |
| WebDriverManager | 6.2.0 | Автоматический подбор и загрузка ChromeDriver |
| Appium Java Client (`io.appium:java-client`) | 9.4.0 | Автоматизация Android-приложения через Appium |
| TestNG | 7.11.0 | Аннотации, assertions, DataProvider, XML-наборы, отчёты |
| Maven Surefire Plugin | 3.5.3 | Запуск TestNG-наборов и формирование отчётов |
| Maven Compiler Plugin | 3.14.0 | Компиляция с `release=17` |
| Appium Server + `uiautomator2` | 2.19.0 / 4.2.9 | Сервер и драйвер для Android UI-автоматизации |

## Диагностика

- **Веб-тесты не открывают Wikipedia:** проверьте доступ к `https://en.wikipedia.org`; при блокировке используйте `web.proxy` или SSH-туннель.
- **Chrome не запускается на Linux от root:** в `BaseWebTest` уже передаётся `--no-sandbox` и `--disable-dev-shm-usage`.
- **Appium не видит устройство:** проверьте `adb devices -l`, `adb -s emulator-5554 shell getprop sys.boot_completed` (должно быть `1`) и `appium driver doctor uiautomator2`.
- **Ошибка UiAutomator2-сервера:** проверьте, что `ANDROID_HOME` и `JAVA_HOME` заданы в окружении, из которого запущен Appium, и порт `android.system.port` не занят.
- **Повторяемость мобильных тестов:** сценарии выполняются последовательно в порядке `testng-mobile.xml`; перед каждым тестом Wikipedia перезапускается через Appium и возвращается на главный экран.
- **Отчёт мобильных тестов не скачался:** проверьте, что на VPS завершился Maven и существует файл `/opt/ui-automation-project/target/surefire-reports/TEST-TestSuite.xml`.
