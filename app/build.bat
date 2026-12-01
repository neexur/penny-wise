@echo off
rem Build PennyWise with Maven (bundled) and produce target\PennyWise.jar
setlocal
cd /d "%~dp0"

maven\apache-maven-3.9.9\bin\mvn.cmd -q -DskipTests package
if errorlevel 1 exit /b 1

echo Build OK: target\PennyWise.jar
