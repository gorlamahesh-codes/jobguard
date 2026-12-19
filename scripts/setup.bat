@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0.."
set "ROOT=%CD%"
set "BACKEND=%ROOT%\jobguard-backend"
set FAIL=0

echo ==============================================
echo  JobGuard - setup check
echo ==============================================

where java >nul 2>nul
if errorlevel 1 (
  echo [ERROR] Java was not found. Install JDK 17 from https://adoptium.net and reopen this window.
  set FAIL=1
) else (
  echo [OK] Java found:
  java -version 2>&1 | findstr /i "version"
  echo      JobGuard needs Java 17 or newer.
)

where javac >nul 2>nul
if errorlevel 1 (
  echo [WARN] javac not found. You may have only a JRE. Install a JDK 17.
) else (
  echo [OK] javac found.
)

where mvn >nul 2>nul
if errorlevel 1 (
  echo [INFO] Global Maven not found - that is fine, the project uses the bundled Maven Wrapper ^(mvnw.cmd^).
) else (
  echo [OK] Maven found.
)

where mysql >nul 2>nul
if errorlevel 1 (
  echo [WARN] mysql.exe is not on PATH. This is OK if MySQL Server 8 is installed and running as a service ^(MySQL80^).
  echo        Check in services.msc, or add "C:\Program Files\MySQL\MySQL Server 8.0\bin" to PATH.
) else (
  echo [OK] MySQL client found.
)

where python >nul 2>nul
if errorlevel 1 (
  where py >nul 2>nul
  if errorlevel 1 (
    echo [ERROR] Python not found. It is only used to serve the frontend. Install from https://www.python.org/downloads/
    set FAIL=1
  ) else (
    echo [OK] Python launcher ^(py^) found.
  )
) else (
  echo [OK] Python found.
)

if not exist "%BACKEND%\mvnw.cmd" (
  echo [ERROR] %BACKEND%\mvnw.cmd is missing. Re-extract the ZIP.
  set FAIL=1
)

if not exist "%BACKEND%\config" mkdir "%BACKEND%\config"
if exist "%BACKEND%\config\application.properties" (
  echo [OK] config\application.properties already exists - not overwritten.
) else (
  set "SECRET="
  for /f "delims=" %%S in ('powershell -NoProfile -Command "-join ((48..57)+(65..90)+(97..122) | Get-Random -Count 48 | ForEach-Object {[char]$_})"') do set "SECRET=%%S"
  if "!SECRET!"=="" (
    echo [ERROR] Could not generate a JWT secret. Edit the config file manually.
    copy "%BACKEND%\application.properties.example" "%BACKEND%\config\application.properties" >nul
  ) else (
    powershell -NoProfile -Command "(Get-Content -Raw '%BACKEND%\application.properties.example') -replace 'REPLACE_WITH_A_LONG_RANDOM_SECRET_AT_LEAST_32_CHARS','!SECRET!' | Set-Content '%BACKEND%\config\application.properties'"
    echo [OK] Created config\application.properties with a fresh random JWT secret.
  )
  echo.
  echo  MANUAL STEP REQUIRED - open this file and set YOUR values:
  echo    %BACKEND%\config\application.properties
  echo      spring.datasource.password   = your MySQL root password
  echo      jobguard.admin.password      = a strong password for the first admin
  echo  Passwords are never stored in the ZIP or in git.
  start notepad "%BACKEND%\config\application.properties"
)

echo.
if "%FAIL%"=="1" (
  echo Setup found problems above. Fix them and run setup.bat again.
  exit /b 1
)
echo Setup check finished. Next: scripts\start-project.bat
endlocal
