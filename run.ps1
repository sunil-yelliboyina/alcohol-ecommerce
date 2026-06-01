# LiquorLux launcher - loads .env safely and runs Spring Boot
$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $projectRoot

# Refresh PATH
$env:Path = [System.Environment]::GetEnvironmentVariable("Path", "Machine") + ";" +
            [System.Environment]::GetEnvironmentVariable("Path", "User")

# Load .env into process environment AND PowerShell $env: (for Maven child process)
$envFile = Join-Path $projectRoot ".env"
if (Test-Path $envFile) {
    Get-Content $envFile | ForEach-Object {
        $line = $_.Trim()
        if ($line -and -not $line.StartsWith("#") -and $line -match '^([^=]+)=(.*)$') {
            $name = $matches[1].Trim()
            $value = $matches[2].Trim()
            Set-Item -Path "env:$name" -Value $value
        }
    }
    Write-Host "Loaded .env (DB_USER=$env:DB_USERNAME)"
} else {
    Write-Host "No .env found - using application-dev.properties defaults"
}

# Find Maven
$mvn = "mvn"
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    $mvnPath = "C:\Tools\apache-maven-3.9.6\bin\mvn.cmd"
    if (Test-Path $mvnPath) { $mvn = $mvnPath }
    else { throw "Maven not found. Install Maven or open project in IntelliJ IDEA." }
}

$port = if ($env:SERVER_PORT) { $env:SERVER_PORT } else { "8080" }
Write-Host "Open http://localhost:$port after startup completes."
Write-Host ""

& $mvn spring-boot:run
