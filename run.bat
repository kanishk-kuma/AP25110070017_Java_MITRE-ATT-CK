@echo off
rem Double-click this file to compile and run the program (Windows).
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
  echo Java JDK not found. Install JDK 17 or newer from https://adoptium.net and try again.
  pause
  exit /b 1
)
if not exist bin mkdir bin
javac -d bin src\attackmap\*.java
if errorlevel 1 (
  echo Compile failed.
  pause
  exit /b 1
)
java -cp bin attackmap.Main %*
echo.
pause
