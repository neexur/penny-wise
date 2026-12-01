$ErrorActionPreference = 'Stop'
$mvnBin = 'C:\Users\Abah\Documents\Craft Anything\i-need-to-build-an\app\maven\apache-maven-3.9.9\bin'
$userPath = [Environment]::GetEnvironmentVariable('Path', 'User')
if ($userPath -notlike "*$mvnBin*") {
    [Environment]::SetEnvironmentVariable('Path', "$userPath;$mvnBin", 'User')
    Write-Host "Added to user PATH: $mvnBin"
} else {
    Write-Host "Already in user PATH."
}
