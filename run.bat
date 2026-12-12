@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
for /r src %%f in (*.java) do @echo %%f>> sources.txt
javac -encoding UTF-8 -d out @sources.txt
del sources.txt
if errorlevel 1 (
    echo Kompilasi gagal.
    pause
    exit /b 1
)
start "" javaw -cp out com.tilematch.Main
