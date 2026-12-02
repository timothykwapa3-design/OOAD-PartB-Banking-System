@echo off
setlocal
cd /d "%~dp0"
where java >nul 2>&1 || (echo Install JDK 21 and configure PATH. & pause & exit /b 1)
where mvn >nul 2>&1 || (echo Install Maven and configure PATH. & pause & exit /b 1)
call mvn -U javafx:run
if errorlevel 1 pause
