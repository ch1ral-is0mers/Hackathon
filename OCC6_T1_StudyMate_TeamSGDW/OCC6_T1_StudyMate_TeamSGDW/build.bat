@echo off
rem ---------------------------------------------------------------------------
rem StudyMate - build the Java backend + Swing front end
rem Run this once, or whenever you change a .java file.
rem ---------------------------------------------------------------------------
setlocal
cd /d "%~dp0"

echo Compiling StudyMate sources ...
if exist "build\classes" rmdir /s /q "build\classes"
mkdir "build\classes" 2>nul
if not exist "build" mkdir "build"

dir /s /b "src\*.java" > "build\sources.txt"
javac -encoding UTF-8 -d "build\classes" @"build\sources.txt"
if errorlevel 1 (
    echo.
    echo Compilation FAILED. Read the javac messages above.
    pause
    exit /b 1
)

echo Compilation OK. Classes are in build\classes.
endlocal
exit /b 0
