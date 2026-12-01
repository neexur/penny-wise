$ErrorActionPreference = 'SilentlyContinue'
$procs = Get-Process java -ErrorAction SilentlyContinue
if ($procs) {
    $procs | ForEach-Object {
        Write-Host "java PID $($_.Id) started $($_.StartTime)"
    }
    $procs | Stop-Process -Force
    Write-Host "Stopped $($procs.Count) java process(es)."
} else {
    Write-Host "No java processes running."
}
Start-Sleep -Seconds 1
$jar = 'C:\Users\Abah\Documents\Craft Anything\i-need-to-build-an\app\target\PennyWise.jar'
if (Test-Path $jar) { Write-Host "jar still present: $((Get-Item $jar).Length) bytes" }
else { Write-Host "jar gone (clean will succeed)" }
