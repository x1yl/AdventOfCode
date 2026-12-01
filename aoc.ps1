#!/usr/bin/env pwsh
# Run the AoC CLI, rebuilding when sources or the JDK changed.
$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
. (Join-Path $root "scripts\common.ps1")

$classes = Join-Path $root "out"
$stamp = Join-Path $classes "aoc\Aoc.class"
$java = Find-JdkTool "java"

$needsBuild = -not (Test-Path $stamp)

if (-not $needsBuild) {
    $newest = Get-ChildItem (Join-Path $root "src") -Recurse -Filter *.java |
        Measure-Object LastWriteTime -Maximum |
        Select-Object -ExpandProperty Maximum
    if ($newest -gt (Get-Item $stamp).LastWriteTime) { $needsBuild = $true }
}

if (-not $needsBuild) {
    # Built by a newer JDK than the one about to run it (an IDE compile, typically).
    $classMajor = Get-ClassFileMajorVersion $stamp
    $javaMajor = Get-JdkMajorVersion $java
    if ($classMajor -and $javaMajor -and $classMajor -gt ($javaMajor + 44)) {
        $needsBuild = $true
    }
}

if ($needsBuild) {
    & (Join-Path $root "build.ps1")
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}

$dataRoot = Join-Path $root "src"
& $java "-Daoc.root=$dataRoot" -cp $classes aoc.Aoc @args
exit $LASTEXITCODE
