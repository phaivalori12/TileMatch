@echo off
setlocal
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -cp "lib\*" -d out src\com\tilematch\*.java src\com\tilematch\dao\*.java src\com\tilematch\database\*.java src\com\tilematch\logic\*.java src\com\tilematch\model\*.java src\com\tilematch\ui\*.java src\com\tilematch\ui\dialog\*.java src\com\tilematch\util\*.java
if errorlevel 1 (
    echo Kompilasi gagal.
    pause
    exit /b 1
)
start "" javaw -cp "out;lib\*" tilematch.Main
