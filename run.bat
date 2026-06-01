@echo off
setlocal EnableExtensions

:: Refresh PATH so Java/Maven are found
for /f "tokens=2*" %%a in ('reg query "HKLM\SYSTEM\CurrentControlSet\Control\Session Manager\Environment" /v Path 2^>nul') do set "SYS_PATH=%%b"
for /f "tokens=2*" %%a in ('reg query "HKCU\Environment" /v Path 2^>nul') do set "USER_PATH=%%b"
set "PATH=%SYS_PATH%;%USER_PATH%"

cd /d "%~dp0"

echo Checking Java...
java -version >nul 2>&1
if errorlevel 1 (
  echo ERROR: Java not found. Close terminal, reopen, or run: winget install EclipseAdoptium.Temurin.17.JDK
  pause
  exit /b 1
)

echo Java OK.

:: Use PowerShell to load .env safely (batch cannot handle & in DB_URL)
where powershell >nul 2>&1
if not errorlevel 1 (
  powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0run.ps1"
  exit /b %ERRORLEVEL%
)

echo Starting without .env loader...
set "MVN=mvn"
if exist "C:\Tools\apache-maven-3.9.6\bin\mvn.cmd" set "MVN=C:\Tools\apache-maven-3.9.6\bin\mvn.cmd"
echo Open http://localhost:8080 after startup completes.
call "%MVN%" spring-boot:run
