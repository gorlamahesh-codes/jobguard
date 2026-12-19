@echo off
setlocal
cd /d "%~dp0..\jobguard-backend"

where java >nul 2>nul
if errorlevel 1 (
  echo [ERROR] Java not found. Install JDK 17 ^(https://adoptium.net^) and try again.
  pause
  exit /b 1
)
if not exist "config\application.properties" (
  echo [ERROR] config\application.properties is missing. Run scripts\setup.bat first.
  pause
  exit /b 1
)
findstr /c:"PUT_YOUR_MYSQL_PASSWORD_HERE" "config\application.properties" >nul
if not errorlevel 1 (
  echo [ERROR] You have not set your MySQL password in jobguard-backend\config\application.properties
  pause
  exit /b 1
)

echo Starting JobGuard backend on http://localhost:8089  ^(first run downloads dependencies - this can take a few minutes^)
echo Health check: http://localhost:8089/api/health
call mvnw.cmd spring-boot:run
if errorlevel 1 (
  echo.
  echo [ERROR] The backend stopped with an error. See documentation\troubleshooting.md
)
pause
