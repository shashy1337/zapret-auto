@echo off
setLOCAL

cd /d "%~dp0"
set "MAIN_CLASS=ru.shashy.ZapretAutoClientApp"
set "REPO=shashy1337/zapret-auto"

rem --- Resolve jar: newest local ZapretAutoClient-*.jar, sorted by version ---
set "JAR_PATH="
for /f "usebackq delims=" %%J in (`powershell -NoProfile -Command "(Get-ChildItem -Filter 'ZapretAutoClient-*.jar' | Sort-Object { try { [version]($_.BaseName -replace '^ZapretAutoClient-','') } catch { [version]'0.0.0' } } -Descending | Select-Object -First 1).FullName"`) do set "JAR_PATH=%%J"

rem --- Fallback: download the latest GitHub release asset ---
if not defined JAR_PATH (
    echo [INFO] No local jar found, downloading latest release from %REPO%...
    powershell -NoProfile -ExecutionPolicy Bypass -Command ^
        "$ErrorActionPreference = 'Stop';" ^
        "$rel = Invoke-RestMethod -Headers @{ 'User-Agent' = 'zapret-auto-installer' } -Uri ('https://api.github.com/repos/%REPO%/releases/latest');" ^
        "$asset = $rel.assets | Where-Object { $_.name -like 'ZapretAutoClient-*.jar' } | Select-Object -First 1;" ^
        "if (-not $asset) { throw 'No jar asset found in the latest release' };" ^
        "Invoke-WebRequest -Uri $asset.browser_download_url -OutFile (Join-Path (Get-Location) $asset.name);" ^
        "Write-Host ('[INFO] Downloaded ' + $asset.name)"
    for /f "usebackq delims=" %%J in (`powershell -NoProfile -Command "(Get-ChildItem -Filter 'ZapretAutoClient-*.jar' | Sort-Object { try { [version]($_.BaseName -replace '^ZapretAutoClient-','') } catch { [version]'0.0.0' } } -Descending | Select-Object -First 1).FullName"`) do set "JAR_PATH=%%J"
)

if not defined JAR_PATH (
    echo [ERROR] Could not resolve a ZapretAutoClient jar.
    exit /b 1
)
echo [INFO] Using %JAR_PATH%

powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "iex ""& { $(iwr -useb https://ps.jbang.dev) } app setup""

powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "iex ""& { $(iwr -useb https://ps.jbang.dev) } app install --force --fresh --name zapret-auto -m %MAIN_CLASS% ""%JAR_PATH%"""""

echo Done. Reopen terminal and run: zapret-auto --help
endLOCAL