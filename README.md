<div align="center">

# AiBuds Studio

**Лёгкий Android-клиент для умных очков на платформе Bluetrum AB Mate / TuneBuds**  
*(копии Meta / XK One Pro и аналоги на родном приложении AiBuds / TuneBuds)*

[![Android 9+](https://img.shields.io/badge/Android-9.0%2B%20(API%2028)-34D399?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Stocky-Vibecoding/CustomAiBudsApp/releases)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-5B9BFF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Latest Release](https://img.shields.io/github/v/release/Stocky-Vibecoding/CustomAiBudsApp?style=for-the-badge&label=Скачать%20APK&color=4F8CFF)](https://github.com/Stocky-Vibecoding/CustomAiBudsApp/releases/latest)
[![License](https://img.shields.io/badge/License-Apache%202.0-64748B?style=for-the-badge)](LICENSE)

[Скачать APK](https://github.com/Stocky-Vibecoding/CustomAiBudsApp/releases/latest) • [Возможности](#возможности) • [Быстрый старт](#быстрый-старт) • [Сборка из исходников](#сборка-из-исходников)

</div>

---

## Возможности

### Связь и управление очками
* **Classic Bluetooth (RFCOMM/SPP) + встроенный BLE-сканер** — поиск новых очков по vendor ID (`0x475A`, `0x455A`, `0x535A`, `0x4D5A`) с автоматическим вычислением Classic MAC и быстрым переподключением.
* **Камера и контроль записи** — съёмка фото, старт/стоп видео с живым таймером и настройкой лимита записи (**1 / 3 / 9 / 12 мин**).
* **Телеметрия и фоновая работа** — фоновый опрос заряда батареи, свободная память, счётчики медиа, датчик снятия очков (автопауза) и `ForegroundService` для стабильной связи при заблокированном экране.

### Медиатека, фото/видео и звук
* **Wi-Fi импорт (LocalOnlyHotspot)** — быстрая выгрузка фото и видео с очков с автоматическими повторами, докачкой и кнопкой очистки памяти очков.
* **Обработка изображения (OpenGL + Media3)** — пресеты цветокоррекции (**Дневной**, **Ночной**), апскейл до **2K (2048×1536)**, электронная стабилизация видео (**EIS**) и корректная EXIF-ориентация фото.
* **Обработка звука в видео (антиперегруз)** — встроенный DSP-процессор на базе `BaseAudioProcessor`:
  * **Антиперегруз** — фильтр высоких частот (90 Гц) против ветра и гула, адаптивное сглаживание клиппинга/треска (подстраивается под 16 кГц и 48 кГц) и мягкий лимитер (`tanh`, потолок ~−1.5 dBFS).
  * **Голос / авто** — срез шума дороги (140 Гц), компрессор для выравнивания речи и лимитер.
  * **Быстрый режим (transmux)** — если включена только обработка звука без цветокора/2K/EIS, видеодорожка копируется без пережатия за пару секунд.

### ИИ-ассистент и авто-сценарии
* **Gemini Vision & Voice** — общение голосом через микрофон очков (SCO или Opus), автоматический снимок с камеры по фразам вроде *«посмотри / прочитай / переведи»*, озвучка ответов прямо в очки, автопереключение резервных моделей при лимитах (`429`) и поддержка собственного прокси/Base URL.
* **Режим Авто (A2DP)** — отключает мультимедийный профиль A2DP на очках (в том числе через плитку в шторке быстрых настроек), чтобы музыка играла на магнитоле, а голос ИИ и звонки шли в очки.
* **Озвучка входящих звонков** — проговаривает имя контакта строго в Bluetooth-гарнитуру без дублирования на динамик телефона.

---

## Быстрый старт

1. Перейди в раздел **[Releases](https://github.com/Stocky-Vibecoding/CustomAiBudsApp/releases/latest)** и скачай `AiBuds-Studio-v*.apk`.
2. Установи приложение на Android 9+ и выдай запрашиваемые разрешения (Bluetooth, геолокация/Wi-Fi рядом, микрофон, контакты для озвучки звонков).
3. Нажми **Подключить очки** → выбери очки из сопряжённых или найди их во вкладке **Поиск (BLE)**.
4. Открой **Настройки** (иконка шестерёнки) и укажи свой **Gemini API Key** (и при необходимости прокси / Base URL).

---

## Структура проекта

Проект очищен от лишних модулей и содержит только ядро **AiBuds Studio**:

```text
android/CyanBridge/app/src/main/java/com/fersaiyan/cyanbridge/
├── ui/
│   ├── AiBudsMainActivity.kt        # Compose UI, встроенный BLE-сканер, медиатека и настройки
│   ├── CarModeTileService.kt        # Плитка «Режим Авто» в шторке быстрых настроек
│   └── MyApplication.kt             # Минимальный класс приложения без фонового балласта
├── devices/tunebuds/
│   ├── TuneBudsProtocol.kt          # Кодек и потоковый парсер протокола Bluetrum AB Mate
│   ├── TuneBudsSppClient.kt         # Classic Bluetooth RFCOMM/SPP транспорт
│   ├── TuneBudsManager.kt           # Управление очками, камерой, памятью и AI-событиями
│   └── AiBudsForegroundService.kt   # Фоновый сервис удержания связи и звонков
├── media/
│   ├── TuneBudsWifiImporter.kt      # Импорт фото/видео по LocalOnlyHotspot + HTTP
│   └── MetaVideoProcessor.kt        # GPU-шейдер цветокора, EIS, 2K-апскейл и Audio DSP
└── ai/
    ├── GeminiGlassAssistant.kt      # Голосовой/визуальный ассистент Gemini с автопереключением моделей
    ├── CarModeAudioManager.kt       # Управление профилем A2DP для режима Авто
    └── IncomingCallAnnouncer.kt     # Озвучка имени звонящего в очки
```

Подробные заметки по протоколу очков находятся в [android/TUNEBUDS_REVERSE_ENGINEERING.md](android/TUNEBUDS_REVERSE_ENGINEERING.md).

---

## Сборка из исходников

Требуется **JDK 17** и Android SDK (compileSdk 36):

```bash
cd android/CyanBridge
./gradlew :app:testDebugUnitTest :app:assembleRelease
```

Готовый APK собирается в `android/CyanBridge/app/build/outputs/apk/release/app-release.apk`.  
Для автоматической сборки и публикации релиза в GitHub Actions достаточно запушить тег вида `v2.4.0` или запустить workflow **Build & Release AiBuds Studio APK** вручную.

---

## Лицензия

Проект распространяется под лицензией **Apache License 2.0** (см. [LICENSE](LICENSE) и [NOTICE](NOTICE)).  
Реализация протокола Bluetrum AB Mate / TuneBuds основана на открытых наработках сообщества **CyanBridge**.
