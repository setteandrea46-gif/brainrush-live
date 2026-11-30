@echo off
setlocal
cd /d "%~dp0"
if not exist brainrush.pid (echo BrainRush non risulta avviato.& exit /b 0)
set /p BRAINRUSH_PID=<brainrush.pid
powershell -NoProfile -ExecutionPolicy Bypass -Command "$p=Get-CimInstance Win32_Process -Filter ('ProcessId=' + %BRAINRUSH_PID%) -ErrorAction SilentlyContinue; if($p -and $p.Name -match '^java' -and $p.CommandLine -like '*brainrush-live-1.0.0-SNAPSHOT.jar*'){Stop-Process -Id %BRAINRUSH_PID% -ErrorAction Stop; exit 0}; exit 2"
if errorlevel 1 (
  echo Il PID non appartiene a BrainRush: nessun processo e' stato terminato.
  exit /b 1
)
del /q brainrush.pid
echo BrainRush arrestato.
endlocal
