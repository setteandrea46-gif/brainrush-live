@echo off
setlocal
cd /d "%~dp0"
if exist brainrush.pid (echo BrainRush risulta gia' avviato. Usa stop.bat.& exit /b 1)
if not exist backend\target\brainrush-live-1.0.0-SNAPSHOT.jar (call setup.bat || exit /b 1)
if not exist logs mkdir logs
set APP_HOST=127.0.0.1
set GAME_MODE=LIVE
set LIVE_PLATFORM=YOUTUBE
set STREAMERBOT_WS_URL=ws://127.0.0.1:8081/
set STREAMERBOT_AUTO_CONNECT=true
set TIKFINITY_AUTO_CONNECT=false
powershell -NoProfile -ExecutionPolicy Bypass -Command "$p=Start-Process -FilePath 'java' -ArgumentList '-jar','target\brainrush-live-1.0.0-SNAPSHOT.jar' -WorkingDirectory '%CD%\backend' -WindowStyle Hidden -PassThru; Set-Content -LiteralPath '%CD%\brainrush.pid' -Value $p.Id"
if errorlevel 1 exit /b 1
echo BrainRush YouTube avviato. Dashboard: http://localhost:8080/admin
start "" "http://localhost:8080/admin"
endlocal
