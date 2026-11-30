@echo off
setlocal
cd /d "%~dp0"
if not exist data\brainrush.db (echo Database non trovato.& exit /b 1)
if not exist backups mkdir backups
powershell -NoProfile -ExecutionPolicy Bypass -Command "$stamp=Get-Date -Format 'yyyyMMdd-HHmmss'; $dest=Join-Path '%CD%\backups' ('brainrush-'+$stamp); New-Item -ItemType Directory -Path $dest | Out-Null; Get-ChildItem -LiteralPath '%CD%\data' -Filter 'brainrush.db*' | Copy-Item -Destination $dest; Write-Host ('Backup creato: '+$dest)"
endlocal
