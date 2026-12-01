#!/usr/bin/env pwsh
# Run the AoC CLI, building first if needed.
$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
. (Join-Path $root "scripts\common.ps1")

$classes = Join-Path $root "out"
$stamp = Join-Path $classes "aoc\Aoc.class"
$newest = Get-ChildItem (Join-Path $root "src") -Recurse -Filter *.java |
    Measure-Object LastWriteTime -Maximum |
    Select-Object -ExpandProperty Maximum
if (-not (Test-Path $stamp) -or $newest -gt (Get-Item $stamp).LastWriteTime) {
    & (Join-Path $root "build.ps1")
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}

$java = Find-JdkTool "java"
$dataRoot = Join-Path $root "src"
& $java "-Daoc.root=$dataRoot" -cp $classes aoc.Aoc @args
exit $LASTEXITCODE
