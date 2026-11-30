@echo off
setlocal
cd /d "%~dp0"
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\import-football-data.ps1
if errorlevel 1 exit /b 1
endlocal
