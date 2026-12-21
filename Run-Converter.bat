@echo off
setlocal
cd /d "%~dp0"
if not exist "pom.xml" (
    echo Project configuration file pom.xml was not found.
    echo Run this file from the project root folder.
    pause
    exit /b 1
)
where mvn >nul 2>nul
if errorlevel 1 (
    echo Maven was not found. Install Apache Maven and make sure mvn is available in PATH.
    pause
    exit /b 1
)
call mvn javafx:run
if errorlevel 1 pause
endlocal
