# Copies the modpack instance to a test instance with the 26.2 WEITER build and Vitrail 0.13.
# The original instance is not changed. Close Prism Launcher before running (it rescans on start).
$ErrorActionPreference = 'Stop'
$instances = Join-Path $env:APPDATA 'PrismLauncher\instances'
$src = Join-Path $instances "tyyme's Fabulously Optimized Modpack"
$dst = Join-Path $instances "tyyme's Fabulously Optimized Modpack (WEITER test)"
$repo = Split-Path -Parent $MyInvocation.MyCommand.Path

if (Test-Path -LiteralPath $dst) { throw "Test instance already exists: $dst" }
Copy-Item -LiteralPath $src -Destination $dst -Recurse

$cfg = Join-Path $dst 'instance.cfg'
(Get-Content -LiteralPath $cfg) -replace "^name=.*", "name=tyyme's Fabulously Optimized Modpack (WEITER test)" |
    Set-Content -LiteralPath $cfg -Encoding utf8

$mods = Join-Path $dst 'minecraft\mods'
Remove-Item -LiteralPath (Join-Path $mods 'vitrail-0.11.0-beta+mc26.2.jar')
Copy-Item -LiteralPath (Join-Path $repo 'libs\vitrail-0.13.0-beta+mc26.2.jar') -Destination $mods
Copy-Item -LiteralPath (Join-Path $repo 'mod\build\libs\weiter-1.1.1+mc26.2.jar') -Destination $mods

Get-ChildItem -LiteralPath $mods -Filter '*vitrail*'
Get-ChildItem -LiteralPath $mods -Filter 'weiter*'
Write-Host "Test instance ready: $dst"
