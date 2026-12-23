# NearLink — Offline Messenger (Android)

Нативное Android-приложение (Kotlin 2.0.21, Jetpack Compose, Material 3, `compileSdk = 35`, `minSdk = 26`, версия **1.0.0**), работающее напрямую через локальную Wi-Fi сеть или мобильную точку доступа **без интернета и облачных серверов**.

## Состав проекта (все 8 частей завершены)

- **Часть 1**: Стартовый экран `NearLink`, экраны `HOST` и `PEOPLE`, анимации и навигация.
- **Часть 2**: Основной интерфейс мессенджера (список чатов, поиск, создание личных и групповых чатов, нижняя навигация на 4 вкладки).
- **Часть 3**: Окно переписки (исходящие/входящие пузыри, разделители дат, ответы, реакции, удаление, копирование, информация о чате).
- **Часть 4**: Профили пользователей, «Мой профиль», роли (`OWNER` / `ADMIN` / `MEMBER`), поиск участников и управление комнатой.
- **Часть 5**: Фото, видео и документы в чатах, просмотрщик медиа, общие медиа, вкладка «Передача», `FileProvider` и экспорт в галерею (`Pictures/NearLink`, `Movies/NearLink`).
- **Часть 6**: Настройки и персонализация (`DARK` / `MIDNIGHT` / `LIGHT`, 5 акцентов, обои чата, масштаб шрифта, форма углов, сжатие фото, автозагрузка, уведомления и приватность).
- **Часть 7**: Нативный Wi-Fi/LAN транспорт без внешних SDK: `NsdManager` (`_localmsg._tcp.`) + UDP Broadcast fallback (`45888`), TCP сокеты (`45889`) со строгим length-prefixed фреймингом (`org.json`), ручное подключение по `IP:порт`, потоковая передача файлов чанками по 64 КБ, синхронизация статусов/реакций/ролей и системные уведомления.
- **Часть 8 (финал)**: Ребрендинг в **NearLink**, адаптивная иконка (чёрный фон `#000000`, логотип `N` с орбитой, волнами Wi-Fi и `<monochrome>` для Android 13+) во всех плотностях (`mdpi`–`xxxhdpi`), аудит светлой темы и контрастности, `proguard-rules.pro`, юнит-тесты `JUnit 4`, релизная сборка в GitHub Actions (`versionCode = 8`, `versionName = "1.0.0"`).

## Иконка приложения NearLink

- `drawable-nodpi/ic_launcher_foreground_art.png` (432×432, прозрачный foreground в безопасной зоне ~64%)
- `drawable-nodpi/ic_launcher_monochrome_art.png` (Android 13+ themed icon)
- `values/colors.xml` и `drawable/ic_launcher_background.xml` (`#000000`)
- Legacy-иконки `ic_launcher.png` и `ic_launcher_round.png` в `mipmap-mdpi` (48), `hdpi` (72), `xhdpi` (96), `xxhdpi` (144), `xxxhdpi` (192).

## Разрешения (`AndroidManifest.xml`)

- `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`, `CHANGE_WIFI_MULTICAST_STATE`
- `NEARBY_WIFI_DEVICES` (`usesPermissionFlags="neverForLocation"`)
- `POST_NOTIFICATIONS` (Android 13+)

## Сборка APK через GitHub Actions

1. Загрузите содержимое архива в GitHub-репозиторий (ветка `main` или `master`).
2. Перейдите во вкладку **Actions** → **Build NearLink Android APK**.
3. Workflow автоматически выполнит:
   - `gradle testDebugUnitTest --no-daemon --stacktrace`
   - `gradle assembleDebug --no-daemon --stacktrace` → артефакт **`NearLink-debug-apk`**
   - `gradle assembleRelease --no-daemon --stacktrace` → артефакт **`NearLink-release-unsigned-apk`**

## Проверка на 2 телефонах

1. Подключите оба устройства к одной Wi-Fi сети **или** включите точку доступа на первом и подключитесь со второго.
2. На первом откройте **HOST**, задайте имя комнаты (по умолчанию `Комната NearLink`) и нажмите **«Запустить комнату»**.
3. На втором откройте **PEOPLE**: выберите комнату из списка или нажмите **«Подключиться по IP»** и введите адрес `IP:порт`.
4. Проверьте обмен текстом, ответами, реакциями, статусами `SENDING → SENT → DELIVERED → READ`, а также отправку фото, видео и документов.
5. Проверьте переключение тем (`DARK` / `MIDNIGHT` / `LIGHT`), смену акцента, очистку кэша, кик/повышение участника владельцем комнаты и остановку/повторный запуск комнаты.
