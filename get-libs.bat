@echo off
cd /d "%~dp0"
mvn dependency:copy-dependencies -DoutputDirectory=lib
pause
