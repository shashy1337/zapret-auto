# zapret-auto

[English](README.md) | [Русский](README.ru.md)

A Windows CLI helper that automatically installs, updates, and autostarts
[zapret](https://github.com/Flowseal/zapret-discord-youtube) (DPI-bypass tool for Discord/YouTube)
straight from its latest GitHub release.

## Requirements

- **Windows 10/11** (the installer, environment variable, shortcuts, and autostart are Windows-only)
- **Java 17+** runtime (jbang can provision it automatically)
- Internet access to `api.github.com` and `github.com`

## Installation

### Quick install (recommended)

Download [`install.bat`](zapret-auto/install.bat) from the [latest release](https://github.com/shashy1337/zapret-auto/releases/latest)
(or clone this repo) and run it:

```bat
install.bat
```

The installer is fully version-agnostic:

1. It looks for the newest `ZapretAutoClient-*.jar` next to the script; if none is found, it downloads the latest release asset from GitHub automatically.
2. It installs [jbang](https://www.jbang.dev/) (if missing).
3. It registers a global command: `jbang app install --name zapret-auto ...`.

Reopen the terminal and verify:

```bat
zapret-auto --help
```

### Manual install

```bat
jbang app install --force --fresh --name zapret-auto -m ru.shashy.ZapretAutoClientApp ZapretAutoClient-1.2.0.jar
```

## Usage

| Command | Options | What it does |
|---|---|---|
| `zapret-auto download` | `-d, --dir` (optional, default: current directory) | Downloads the latest zapret release zip to `<dir>\ZapretAuto\zapret_latest.zip` without extracting |
| `zapret-auto install` | `-d, --dir` (optional, default: current directory) | Full setup: downloads the zip if missing, extracts it into `<dir>\ZapretAuto\`, removes stale version directories, deletes the zip, and sets the persistent user environment variable `ZapretAuto` to the install directory |
| `zapret-auto update` | — | Re-downloads the latest release into the directory from `%ZapretAuto%`, extracts it, cleans up superseded version directories |
| `zapret-auto create-shortcut` | `-p, --path` (**required**) | Creates `Zapret.lnk` in the Windows Startup folder pointing at the given `.bat`/`.exe` so zapret starts with Windows |
| `zapret-auto delete-shortcut` | — | Removes the startup shortcut |

### Typical flow

```bat
:: 1. Install zapret into C:\Tools (creates C:\Tools\ZapretAuto and sets %ZapretAuto%)
zapret-auto install -d C:\Tools

:: 2. Autostart a specific profile at login
zapret-auto create-shortcut -p "C:\Tools\ZapretAuto\zapret-discord-youtube-2.0.0\general (ALT3).bat"

:: 3. Later — update to the newest release; the shortcut keeps working
zapret-auto update
```

> **Note:** `setx` only affects new processes. After `install`, open a **new** terminal before running `update`.

## How updates stay clean

- Each release extracts into a version-specific directory (`ZapretAuto\zapret-discord-youtube-X.Y.Z\`).
- After every `install`/`update`, superseded version directories are removed automatically — only the newest one remains.
- If the startup shortcut points inside a version directory, zapret-auto creates a stable launcher (`ZapretAuto\zapret-startup.vbs`) instead: at logon it resolves the **newest** version directory and runs your selected `.bat` from there. Shortcuts therefore survive any number of updates.

```
Startup\Zapret.lnk → ZapretAuto\zapret-startup.vbs → <newest zapret-discord-youtube-X.Y.Z>\<your>.bat
```

## Building from source

```bash
mvn clean package   # runs tests, produces target/ZapretAutoClient-<version>.jar (fat jar)
java -jar target/ZapretAutoClient-1.2.0.jar --help
```

Requires JDK 17+ to run; builds fine on newer JDKs (Lombok is registered as an explicit annotation processor path).

## Security notice

⚠️ **Never run PowerShell one-liners from issue/release comments** that download and execute remote code
(`iex (irm ...)`, especially with obfuscated URLs). This project's fixes always ship as versioned releases.
If you ever executed such a command, treat the machine as compromised: rotate passwords and inspect startup items
and scheduled tasks.

## License

No license file is currently specified. All rights reserved by the author unless stated otherwise.