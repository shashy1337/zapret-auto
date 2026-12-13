# zapret-auto

[English](README.md) | [Русский](README.ru.md)

Windows-утилита командной строки, которая автоматически устанавливает, обновляет и добавляет в автозапуск
[zapret](https://github.com/Flowseal/zapret-discord-youtube) (инструмент обхода DPI-блокировок Discord/YouTube)
прямо из последнего релиза на GitHub.

## Требования

- **Windows 10/11** (установщик, переменная окружения, ярлыки и автозапуск работают только в Windows)
- **Java 17+** (jbang может установить её автоматически)
- Доступ к `api.github.com` и `github.com`

## Установка

### Быстрая установка (рекомендуется)

Скачайте [`install.bat`](zapret-auto/install.bat) из [последнего релиза](https://github.com/shashy1337/zapret-auto/releases/latest)
(или склонируйте репозиторий) и запустите его:

```bat
install.bat
```

Установщик не привязан к версии:

1. Ищет самый свежий `ZapretAutoClient-*.jar` рядом со скриптом; если не нашёл — сам скачивает ассет последнего релиза с GitHub.
2. Устанавливает [jbang](https://www.jbang.dev/), если его нет.
3. Регистрирует глобальную команду: `jbang app install --name zapret-auto ...`.

Откройте новый терминал и проверьте:

```bat
zapret-auto --help
```

### Ручная установка

```bat
jbang app install --force --fresh --name zapret-auto -m ru.shashy.ZapretAutoClientApp ZapretAutoClient-1.3.0.jar
```

## Использование

| Команда | Опции | Что делает |
|---|---|---|
| `zapret-auto download` | `-d, --dir` (необязательно, по умолчанию — текущая папка) | Скачивает zip последнего релиза zapret в `<dir>\ZapretAuto\zapret_latest.zip` без распаковки |
| `zapret-auto install` | `-d, --dir` (необязательно, по умолчанию — текущая папка) | Полная установка: скачивает zip при необходимости, распаковывает в `<dir>\ZapretAuto\`, удаляет устаревшие версионные папки, удаляет zip и прописывает постоянную переменную окружения пользователя `ZapretAuto` на путь установки |
| `zapret-auto update` | — | Скачивает последний релиз в папку из `%ZapretAuto%`, распаковывает его и удаляет замещённые версионные папки |
| `zapret-auto create-shortcut` | `-p, --path` (**обязательно**) | Создаёт `Zapret.lnk` в папке автозагрузки Windows на указанный `.bat`/`.exe`, чтобы zapret запускался вместе с системой |
| `zapret-auto delete-shortcut` | — | Удаляет ярлык автозапуска |

### Типичный сценарий

```bat
:: 1. Установить zapret в C:\Tools (создаст C:\Tools\ZapretAuto и переменную %ZapretAuto%)
zapret-auto install -d C:\Tools

:: 2. Добавить выбранный профиль в автозапуск
zapret-auto create-shortcut -p "C:\Tools\ZapretAuto\zapret-discord-youtube-2.0.0\general (ALT3).bat"

:: 3. Позже — обновиться до последнего релиза; ярлык продолжит работать
zapret-auto update
```

> **Примечание:** `setx` действует только на новые процессы. После `install` откройте **новый** терминал, прежде чем запускать `update`.

## Как устроено обновление

- Каждый релиз распаковывается в версионную папку (`ZapretAuto\zapret-discord-youtube-X.Y.Z\`).
- После каждого `install`/`update` замещённые версионные папки удаляются автоматически — остаётся только свежайшая.
- Если ярлык автозапуска указывает внутрь версионной папки, zapret-auto создаёт не прямой ярлык на файл, а стабильный launcher (`ZapretAuto\zapret-startup.vbs`): при входе в систему он находит **самую свежую** версионную папку и запускает выбранный `.bat` оттуда. Благодаря этому ярлык переживает любое количество обновлений.

```
Startup\Zapret.lnk → ZapretAuto\zapret-startup.vbs → <самая свежая zapret-discord-youtube-X.Y.Z>\<ваш>.bat
```

## Сборка из исходников

```bash
mvn clean package   # запускает тесты, создаёт target/ZapretAutoClient-<version>.jar (fat jar)
java -jar target/ZapretAutoClient-1.3.0.jar --help
```

Для запуска нужна JDK 17+; сборка работает и на более новых JDK (Lombok подключён как явный annotation processor path).

## Лицензия

Файл лицензии пока не указан. Все права защищены автором, если не указано иное.