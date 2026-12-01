$ErrorActionPreference = 'Stop'
$dst = 'C:\Tools\apache-maven-3.9.9'
# User-scope PATH (machine scope needs admin rights we don't have)
$p = [Environment]::GetEnvironmentVariable('Path', 'User')
if ($p -notlike '*C:\Tools\apache-maven-3.9.9\bin*') {
    [Environment]::SetEnvironmentVariable('Path', "$p;$dst\bin", 'User')
    Write-Host "Added to User PATH"
} else {
    Write-Host "Already in User PATH"
}
Write-Host "User PATH now: $([Environment]::GetEnvironmentVariable('Path', 'User'))"
