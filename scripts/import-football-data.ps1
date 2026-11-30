$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$releaseUri = 'https://api.github.com/repos/florentfougeres/OpenFootballBase-Data/releases/latest'
$headers = @{ 'User-Agent' = 'BrainRush-Live-Importer' }
$importDir = Join-Path $root 'data/import/openfootballbase'
$toolDir = Join-Path $root 'data/tools/duckdb'
New-Item -ItemType Directory -Force $importDir,$toolDir | Out-Null

if (-not (Test-Path (Join-Path $importDir 'manifest.json'))) {
  $release = Invoke-RestMethod -Headers $headers $releaseUri
  $asset = $release.assets | Where-Object name -eq 'openfootballbase-data.tar.gz' | Select-Object -First 1
  if (-not $asset) { throw 'OpenFootballBase release asset not found.' }
  $archive = Join-Path $importDir $asset.name
  Invoke-WebRequest -Headers $headers $asset.browser_download_url -OutFile $archive
  tar -xzf $archive -C $importDir
}

$duckdb = Join-Path $toolDir 'duckdb.exe'
if (-not (Test-Path $duckdb)) {
  $duckRelease = Invoke-RestMethod -Headers $headers 'https://api.github.com/repos/duckdb/duckdb/releases/latest'
  $duckAsset = $duckRelease.assets | Where-Object name -Match 'cli-windows-amd64.zip$' | Select-Object -First 1
  $duckArchive = Join-Path $toolDir 'duckdb.zip'
  Invoke-WebRequest -Headers $headers $duckAsset.browser_download_url -OutFile $duckArchive
  Expand-Archive -Force $duckArchive $toolDir
}

Push-Location $root
try {
  & $duckdb -no-agent -c ".read scripts/football-export.sql"
  if ($LASTEXITCODE -eq 0) { node scripts/download-club-assets.mjs; node scripts/download-player-assets.mjs }
} finally { Pop-Location }
if ($LASTEXITCODE -ne 0) { throw 'Football dataset export failed.' }
$seed = Get-Content (Join-Path $root 'backend/src/main/resources/data/football-seed.json') -Raw | ConvertFrom-Json
$careerCount = ($seed.careers | Measure-Object).Count
$careerClubIds = @($seed.careers.clubExternalId | Sort-Object -Unique)
$careerClubCount = $careerClubIds.Count
$crestCount = if (Test-Path (Join-Path $root 'backend/src/main/resources/data/club-assets.json')) { (Get-Content (Join-Path $root 'backend/src/main/resources/data/club-assets.json') -Raw | ConvertFrom-Json).Count } else { 0 }
$photoCount = if (Test-Path (Join-Path $root 'backend/src/main/resources/data/player-assets.json')) { (Get-Content (Join-Path $root 'backend/src/main/resources/data/player-assets.json') -Raw | ConvertFrom-Json).Count } else { 0 }
$crestIds = if (Test-Path (Join-Path $root 'backend/src/main/resources/data/club-assets.json')) { @((Get-Content (Join-Path $root 'backend/src/main/resources/data/club-assets.json') -Raw | ConvertFrom-Json).externalId) } else { @() }
$clubCount = (@($careerClubIds + $crestIds) | Sort-Object -Unique | Measure-Object).Count
[ordered]@{ generatedAt=(Get-Date).ToUniversalTime().ToString('o'); source='OpenFootballBase-Data'; players=$seed.Count; careerEntries=$careerCount; clubs=$clubCount; careerClubs=$careerClubCount; photos=$photoCount; crests=$crestCount } |
  ConvertTo-Json | Set-Content (Join-Path $root 'data/reports/football-import-report.json') -Encoding utf8
Write-Host "Prepared $($seed.Count) verified players, $careerCount career entries, $clubCount clubs, $photoCount licensed photos and $crestCount licensed crests."
