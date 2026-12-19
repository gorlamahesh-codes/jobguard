@echo off
setlocal
cd /d "%~dp0..\jobguard-frontend"

set "PY="
where python >nul 2>nul && set "PY=python"
if not defined PY (
  where py >nul 2>nul && set "PY=py"
)
if not defined PY (
  echo [ERROR] Python not found. Install it from https://www.python.org/downloads/ ^(tick "Add python.exe to PATH"^).
  pause
  exit /b 1
)

echo Serving the frontend on http://localhost:5500  ^(press Ctrl+C to stop^)
%PY% -m http.server 5500
pause
