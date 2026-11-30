@echo off
setlocal
cd /d "%~dp0"
echo [BrainRush] Verifica prerequisiti...
where java >nul 2>nul || (echo Java 21 non trovato.& exit /b 1)
where node >nul 2>nul || (echo Node.js non trovato.& exit /b 1)
where npm >nul 2>nul || (echo npm non trovato.& exit /b 1)
java -version 2>&1 | findstr /R /C:"version \"21" >nul || (echo E' richiesto Java 21.& exit /b 1)
if not exist logs mkdir logs
if not exist data mkdir data
if not exist backups mkdir backups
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
echo Setup completato. Avvia con start-demo.bat
endlocal
