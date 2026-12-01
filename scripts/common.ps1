# Shared helpers for the PowerShell build/run scripts.

function Find-JdkTool {
    param([Parameter(Mandatory = $true)][string]$Name)

    if ($env:JAVA_HOME) {
        $candidate = Join-Path $env:JAVA_HOME "bin\$Name.exe"
        if (Test-Path $candidate) { return $candidate }
    }

    $command = Get-Command $Name -ErrorAction SilentlyContinue
    if ($command) { return $command.Source }

    $searchRoots = @(
        (Join-Path $env:USERPROFILE ".jdks"),
        "C:\Program Files\Java",
        "C:\Program Files\Eclipse Adoptium",
        "C:\Program Files\Microsoft",
        "C:\Program Files\Amazon Corretto",
        "C:\Program Files\Zulu",
        "C:\Program Files\Android\Android Studio\jbr"
    )

    foreach ($searchRoot in $searchRoots) {
        if (-not $searchRoot -or -not (Test-Path $searchRoot)) { continue }
        $candidate = Get-ChildItem $searchRoot -Directory -ErrorAction SilentlyContinue |
            Sort-Object Name -Descending |
            ForEach-Object { Join-Path $_.FullName "bin\$Name.exe" } |
            Where-Object { Test-Path $_ } |
            Select-Object -First 1
        if ($candidate) { return $candidate }
    }

    throw "Could not find '$Name'. Install JDK 21+ or set JAVA_HOME."
}

# Feature release of the JDK that owns JavaExe, from its release file (21, 25, ...).
function Get-JdkMajorVersion {
    param([Parameter(Mandatory = $true)][string]$JavaExe)

    $jdk = Split-Path (Split-Path $JavaExe -Parent) -Parent
    $release = Join-Path $jdk "release"
    if (-not (Test-Path $release)) { return $null }

    $match = Select-String -Path $release -Pattern '^JAVA_VERSION="(\d+)' -List
    if (-not $match) { return $null }
    return [int]$match.Matches[0].Groups[1].Value
}

# Class file major version, e.g. 65 for Java 21 (major = release + 44).
function Get-ClassFileMajorVersion {
    param([Parameter(Mandatory = $true)][string]$Path)

    if (-not (Test-Path $Path)) { return $null }
    $bytes = [System.IO.File]::ReadAllBytes($Path)
    if ($bytes.Length -lt 8) { return $null }
    return ([int]$bytes[6] * 256) + [int]$bytes[7]
}
