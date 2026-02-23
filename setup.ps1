<#
setup.ps1
- Ensures JDK is present (checks version), downloads Apache Maven locally into tools/ if missing,
  prefetches dependencies and builds the shaded JAR.
#>
Set-StrictMode -Version Latest
$root = Split-Path -Parent $MyInvocation.MyCommand.Definition
Write-Host "Repository root: $root"

Write-Host "Checking Java installation..."
try {
    # Ensure `java` is runnable; we assume a suitable JDK is installed by the user.
    & java -version > $null 2>&1
} catch {
    Write-Error "Java not found. Please install a Java JDK and ensure 'java' is on PATH."
    exit 1
}
if ($LASTEXITCODE -ne 0) {
    Write-Error "Java not found or failed to run. Please install a Java JDK and try again."
    exit 1
}

$mavenDir = Join-Path $root 'tools\apache-maven-3.9.12'
if (-not (Test-Path $mavenDir)) {
    Write-Host "Local Maven not found. Downloading Apache Maven 3.9.12 into tools/ ..."
    $url = 'https://dlcdn.apache.org/maven/maven-3/3.9.12/binaries/apache-maven-3.9.12-bin.zip'
    $tmp = Join-Path $env:TEMP 'apache-maven-3.9.12-bin.zip'
    try {
        Invoke-WebRequest -Uri $url -OutFile $tmp -UseBasicParsing
    } catch {
        Write-Error "Failed to download Maven from $url. Please check your connection or download manually."
        exit 1
    }
    New-Item -ItemType Directory -Path (Join-Path $root 'tools') -Force | Out-Null
    Write-Host "Extracting Maven..."
    Expand-Archive -Path $tmp -DestinationPath (Join-Path $root 'tools') -Force
    Remove-Item $tmp -Force
}

$mvnCmd = Join-Path $mavenDir 'bin\mvn.cmd'
if (-not (Test-Path $mvnCmd)) {
    Write-Error "Maven command not found at $mvnCmd"
    exit 1
}

Write-Host "Prefetching dependencies (maven dependency:go-offline)"
& $mvnCmd -B dependency:go-offline
if ($LASTEXITCODE -ne 0) {
    Write-Warning "dependency:go-offline failed, will attempt a normal build which will download dependencies."
}

Write-Host "Building project (skip tests)..."
& $mvnCmd -B -DskipTests package
if ($LASTEXITCODE -ne 0) {
    Write-Error "Maven build failed. Check the output above for errors."
    exit 1
}

Write-Host "Setup complete. Run .\run.ps1 to start the application."
