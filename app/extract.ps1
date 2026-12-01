$ErrorActionPreference = 'Stop'
Write-Host "cwd: $(Get-Location)"
Write-Host "zip exists: $(Test-Path 'maven.zip')"
$dest = Join-Path (Get-Location) 'maven'
Add-Type -AssemblyName System.IO.Compression.FileSystem
[System.IO.Compression.ZipFile]::ExtractToDirectory((Join-Path (Get-Location) 'maven.zip'), $dest)
Get-ChildItem $dest | ForEach-Object { Write-Host $_.Name }
