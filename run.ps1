<#
run.ps1
- Finds the built shaded JAR in target/ and runs it.
#>
Set-StrictMode -Version Latest
$root = Split-Path -Parent $MyInvocation.MyCommand.Definition

$target = Join-Path $root 'target'
if (-not (Test-Path $target)) {
    Write-Error "target/ directory not found. Run setup.ps1 or build the project first."
    exit 1
}

# Prefer shaded jar
$jar = Get-ChildItem -Path $target -Recurse -Filter '*-shaded.jar' -ErrorAction SilentlyContinue | Select-Object -First 1
if (-not $jar) {
    # fallback to any jar that is not a sources/javadoc jar
    $jar = Get-ChildItem -Path $target -Recurse -Filter '*.jar' | Where-Object { $_.Name -notmatch 'sources|javadoc' } | Select-Object -First 1
}
if (-not $jar) {
    Write-Error "No runnable JAR found in target/. Please run setup.ps1 or 'mvn package' first."
    exit 1
}

Write-Host "Running $($jar.FullName)"
& java -jar "$($jar.FullName)"
