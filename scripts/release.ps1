# Builds the Android APKs and the Windows installer from the current commit and publishes them as one
# GitHub release, under the same file names every time so the download links never change.
#   powershell -ExecutionPolicy Bypass -File scripts\release.ps1            build and publish
#   powershell -ExecutionPolicy Bypass -File scripts\release.ps1 -DryRun    build only
param(
    [switch]$DryRun,
    [string]$Repo = 'cryptomonkeh/nuviomobile',
    [string]$LibmpvDir = "$HOME\libmpv-runtime-copy",
    [string]$JavaHome = "$HOME\jdk21-temurin\jdk-21.0.13.1+2"
)
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
Set-Location $root

# The download page is public: nothing but signing details may be configured, or it would be built in.
# The one exception is the Google sign-in client, which has to ship inside the app to work at all.
$allowed = 'sdk.dir', 'GOOGLE_DRIVE_CLIENT_ID', 'GOOGLE_DRIVE_CLIENT_SECRET'
$extra = @(Get-Content local.properties | Where-Object { $_ -match '^\s*[^#\s][^=]*=\s*\S' } |
    ForEach-Object { $_.Split('=')[0].Trim() } | Where-Object { $_ -notin $allowed -and $_ -notlike 'NUVIO_RELEASE_*' })
$extra += @(Get-ChildItem env: | Where-Object { $_.Name -match '^(NUVIO_SUPABASE|SENTRY_|TMDB_|LIVETV_|TRAKT_|SIMKL_)' } | ForEach-Object Name)
if ($extra) { throw "Not publishing: these settings would be built into the app: $($extra -join ', ')" }

if (git status --porcelain) { throw 'Commit your changes first: the version number comes from the commit count.' }
if (-not (Test-Path "$LibmpvDir\libmpv-2.dll")) { throw "libmpv-2.dll not found in $LibmpvDir." }
git fetch -q origin
$sha = git rev-parse HEAD
if (-not (git branch -r --contains $sha)) { throw 'Push this commit first, so the published source matches the download.' }
$count = [int](git rev-list --count HEAD)
$env:JAVA_HOME = $JavaHome

function Invoke-Build([string]$arguments, [string]$log) {
    cmd /c ".\gradlew.bat $arguments --console=plain > `"$log`" 2>&1"
    if ($LASTEXITCODE -ne 0) { throw "Build failed, see $log" }
}

# Windows first: its version already counts the commits.
Invoke-Build ":composeApp:packageMsi -Pnuvio.windows.libmpv.runtimeDir=$($LibmpvDir -replace '\\','/')" "$env:TEMP\release-msi.log"
$msi = Get-ChildItem "$root\composeApp\build\compose\binaries\main\msi\*.msi" | Sort-Object LastWriteTime | Select-Object -Last 1
$version = [regex]::Match($msi.Name, '-([\d.]+)\.msi').Groups[1].Value
if (-not $version) { throw "No version in $($msi.Name)" }

# Android gets the same number, so its updater can tell a newer release from the one installed.
Invoke-Build ":androidApp:assembleFullRelease -Pnuvio.app.versionName=$version -Pnuvio.app.versionCode=$count" "$env:TEMP\release-apk.log"

$dist = "$root\composeApp\build\release-dist"
if (Test-Path $dist) { Remove-Item "$dist\*" -Force } else { New-Item -ItemType Directory -Force $dist | Out-Null }
Copy-Item $msi.FullName "$dist\NuvioPlusIPTV-windows.msi"
foreach ($abi in 'arm64-v8a', 'armeabi-v7a') {
    $apk = "$root\androidApp\build\outputs\apk\full\release\androidApp-full-$abi-release.apk"
    if (-not (Test-Path $apk)) { throw "Missing $apk" }
    Copy-Item $apk "$dist\NuvioPlusIPTV-android-$abi.apk"
}

if ($DryRun) { "Built $version into $dist (not published)."; return }

$base = "https://github.com/$Repo/releases/latest/download"
$notes = @"
Unofficial build of Nuvio + IPTV (homelessbrian/NuvioPlusIPTV-Mobile). Not affiliated with or supported by its authors.
Source: https://github.com/$Repo/tree/$sha (GPL-3.0). The Windows installer includes libmpv (https://mpv.io).

**Windows:** [download the installer]($base/NuvioPlusIPTV-windows.msi). It is not code-signed, so Windows may warn you: More info, then Run anyway.

**Android phone or tablet:** [download]($base/NuvioPlusIPTV-android-arm64-v8a.apk) and open the file. If you already have the original Nuvio + IPTV, Android will refuse to install over it. Back up your playlists before removing it.

**Android TV, Google TV, Fire TV:** in the free Downloader app, enter $base/NuvioPlusIPTV-android-armeabi-v7a.apk (older sticks and most TVs) or the arm64-v8a file above. TV use is not yet tested.

**Same setup on every device:** open Live TV settings, find Backup, then Google Drive, and choose Sign in with Google. Enter the code on your phone. Your playlists, logins and service keys follow you. [Privacy](https://cryptomonkeh.github.io/NuvioMobile/privacy.html).

No playlists or logins are included.
"@
$notesFile = "$env:TEMP\release-notes.md"
Set-Content -LiteralPath $notesFile -Value $notes -Encoding utf8
$assets = @(Get-ChildItem $dist | ForEach-Object FullName)
& gh release create "v$version" @assets --repo $Repo --target $sha --title "Nuvio + IPTV $version" --notes-file $notesFile
if ($LASTEXITCODE -ne 0) { throw 'Publishing failed.' }
"Published $version : https://github.com/$Repo/releases/latest"
