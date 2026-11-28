@echo off
cd /d "%~dp0"
java -jar dist\talleres-educativos-t4.jar
if errorlevel 1 pause
