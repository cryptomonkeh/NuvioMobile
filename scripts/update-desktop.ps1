# Builds the Windows app from the current commit and installs it over the old copy (same folder, same
# desktop shortcut). Run:  powershell -ExecutionPolicy Bypass -File scripts\update-desktop.ps1
param(
    [string]$LibmpvDir = "$HOME\libmpv-runtime-copy",
    [string]$JavaHome = "$HOME\jdk21-temurin\jdk-21.0.13.1+2"
)
$ErrorActionPreference = 'Stop'
$repo = Split-Path $PSScriptRoot -Parent
Set-Location $repo

if (Get-Process NuvioPlusIPTV -ErrorAction SilentlyContinue) { throw 'Close Nuvio + IPTV first, then run this again.' }
if (-not (Test-Path "$LibmpvDir\libmpv-2.dll")) { throw "libmpv-2.dll not found in $LibmpvDir (without it videos would not play)." }
if (git status --porcelain) { throw 'Commit your changes first: the version number comes from the commit count.' }

$env:JAVA_HOME = $JavaHome
$log = "$env:TEMP\nuvioplus-desktop-build.log"
cmd /c ".\gradlew.bat :composeApp:packageMsi -Pnuvio.windows.libmpv.runtimeDir=$($LibmpvDir -replace '\\','/') --console=plain > `"$log`" 2>&1"
if ($LASTEXITCODE -ne 0) { throw "Build failed, see $log" }
$outDir = "$repo\composeApp\build\compose\binaries\main\msi"
$msi = Get-ChildItem "$outDir\*.msi" | Sort-Object LastWriteTime | Select-Object -Last 1

$install = Start-Process msiexec.exe -ArgumentList "/i `"$($msi.FullName)`" /passive /norestart" -PassThru -Wait
if ($install.ExitCode -ne 0) { throw "Install failed (msiexec $($install.ExitCode))" }

$app = "$env:LOCALAPPDATA\NuvioPlusIPTV"
$installed = [regex]::Match((Get-Content "$app\app\NuvioPlusIPTV.cfg" -Raw), 'jpackage\.app-version=([\d.]+)').Groups[1].Value
$built = [regex]::Match($msi.Name, '-([\d.]+)\.msi').Groups[1].Value
if ($installed -ne $built) { throw "Installed version is $installed but $built was built." }
$shortcut = Join-Path ([Environment]::GetFolderPath('Desktop')) 'NuvioPlusIPTV.lnk'
if (-not (Test-Path $shortcut)) { throw 'The desktop shortcut is missing.' }

Get-ChildItem "$outDir\*.msi" | Where-Object FullName -ne $msi.FullName | Remove-Item
"Installed $installed. Desktop shortcut: $shortcut"
