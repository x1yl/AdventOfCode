#!/usr/bin/env pwsh
# Compile every Java source under src/ into out/.
$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
. (Join-Path $root "scripts\common.ps1")

$javac = Find-JdkTool "javac"
$out = Join-Path $root "out"

if (Test-Path $out) { Remove-Item -Recurse -Force $out }
New-Item -ItemType Directory -Path $out | Out-Null

$sources = @(Get-ChildItem (Join-Path $root "src") -Recurse -Filter *.java | ForEach-Object { $_.FullName })
if ($sources.Count -eq 0) { throw "No Java sources found under src/." }

& $javac -encoding UTF-8 --release 21 -d $out @sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "Compiled $($sources.Count) source file(s) to $out"
