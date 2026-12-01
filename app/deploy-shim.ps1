$ErrorActionPreference = 'Stop'
$dest = Join-Path $env:USERPROFILE '.local\bin'
if (-not (Test-Path $dest)) { New-Item -ItemType Directory -Path $dest | Out-Null }
Copy-Item -Path 'mvn.exe' -Destination (Join-Path $dest 'mvn.exe') -Force
Write-Host "Copied mvn.exe to $dest"
Get-ChildItem $dest | ForEach-Object { Write-Host $_.Name }
