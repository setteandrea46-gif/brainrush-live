@echo off
setlocal
cd /d "%~dp0"
if exist brainrush.pid (
  echo BrainRush risulta gia' avviato. Usa stop.bat prima di riavviare.
  exit /b 1
)
if not exist backend\target\brainrush-live-1.0.0-SNAPSHOT.jar (
  echo Build non trovato: eseguo setup.bat...
  call setup.bat || exit /b 1
)
if not exist logs mkdir logs
set GAME_MODE=DEMO
set APP_HOST=127.0.0.1
powershell -NoProfile -ExecutionPolicy Bypass -Command "$p=Start-Process -FilePath 'java' -ArgumentList '-jar','target\brainrush-live-1.0.0-SNAPSHOT.jar' -WorkingDirectory '%CD%\backend' -WindowStyle Hidden -PassThru; Set-Content -LiteralPath '%CD%\brainrush.pid' -Value $p.Id"
if errorlevel 1 exit /b 1
echo Attendo il servizio locale...
for /L %%i in (1,1,40) do (
  powershell -NoProfile -Command "try {(Invoke-WebRequest -UseBasicParsing http://127.0.0.1:8080/api/public/snapshot -TimeoutSec 1).StatusCode} catch {0}" | findstr "200" >nul && goto ready
  powershell -NoProfile -Command "Start-Sleep -Seconds 1"
)
echo Avvio non completato. Controlla logs\brainrush.log
exit /b 1
:ready
echo BrainRush DEMO attivo su http://localhost:8080/live
start "" "http://localhost:8080/live"
endlocal
