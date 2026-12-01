@echo off
rem Forwarder so `mvn` works in this project even though Maven lives in .\maven\
rem (Windows runs a command from the current folder before searching the PATH.)
call "%~dp0maven\apache-maven-3.9.9\bin\mvn.cmd" %*
exit /b %errorlevel%
