@echo off
setlocal
cd /d "%~dp0"
echo [BrainRush] Verifica prerequisiti...
where java >nul 2>nul || (echo Java 21 non trovato.& exit /b 1)
where node >nul 2>nul || (echo Node.js non trovato.& exit /b 1)
where npm >nul 2>nul || (echo npm non trovato.& exit /b 1)
for /f "tokens=3" %%J in ('java -version 2^>^&1 ^| findstr /i "version"') do set "BRAINRUSH_JAVA_VERSION=%%~J"
for /f "tokens=1 delims=." %%M in ("%BRAINRUSH_JAVA_VERSION%") do set "BRAINRUSH_JAVA_MAJOR=%%M"
if not "%BRAINRUSH_JAVA_MAJOR%"=="21" (echo E' richiesto Java 21. Versione rilevata: %BRAINRUSH_JAVA_VERSION%& exit /b 1)
if not exist logs mkdir logs
if not exist data mkdir data
if not exist backups mkdir backups
if not exist tools mkdir tools
if not exist tools\cloudflared.exe (
  echo [BrainRush] Download Cloudflare Tunnel ufficiale...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest -UseBasicParsing 'https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-windows-amd64.exe' -OutFile 'tools\cloudflared.exe'" || (echo Download cloudflared fallito.& exit /b 1)
)
tools\cloudflared.exe --version || (echo cloudflared.exe non valido.& exit /b 1)
echo [BrainRush] Installazione frontend...
pushd frontend
call npm ci || (popd & exit /b 1)
call npm run build || (popd & exit /b 1)
popd
echo [BrainRush] Test e build backend...
pushd backend
set "MAVEN_USER_HOME=%CD%\.m2-cache"
call mvnw.cmd -Dmaven.repo.local=.m2-cache test package || (popd & exit /b 1)
popd
echo.
echo Setup completato. Avvia con start-tiktok.bat, start-youtube.bat o start-demo.bat
endlocal
