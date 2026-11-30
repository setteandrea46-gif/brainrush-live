$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$backend = Start-Process -FilePath "$root\backend\mvnw.cmd" -ArgumentList '-Dmaven.repo.local=.m2-cache','spring-boot:run' -WorkingDirectory "$root\backend" -WindowStyle Hidden -PassThru
try {
  Push-Location "$root\frontend"
  npm run dev
} finally {
  Pop-Location
  if (-not $backend.HasExited) { Stop-Process -Id $backend.Id }
}
