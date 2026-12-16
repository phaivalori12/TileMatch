@echo off
setlocal
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -d out src\com\tilematch\*.java
if errorlevel 1 (
    echo Kompilasi gagal.
    pause
    exit /b 1
)
start "" javaw -cp out tilematch.MainFrame
