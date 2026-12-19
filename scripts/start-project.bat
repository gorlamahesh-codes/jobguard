@echo off
setlocal
set "HERE=%~dp0"

echo Starting JobGuard backend and frontend in separate windows...
start "JobGuard Backend" cmd /k ""%HERE%start-backend.bat""
timeout /t 2 /nobreak >nul
start "JobGuard Frontend" cmd /k ""%HERE%start-frontend.bat""

echo.
echo  Backend  : http://localhost:8089/api/health   ^(ready after the log shows "Started JobguardApplication"^)
echo  Frontend : http://localhost:5500
echo.
echo Opening the browser in 8 seconds...
timeout /t 8 /nobreak >nul
start "" http://localhost:5500
endlocal
