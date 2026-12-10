@echo off
rem ---------------------------------------------------------------------------
rem StudyMate - start the desktop application
rem   run.bat            normal start (loads data\*.txt)
rem   run.bat --reset    reload the demo campus data
rem ---------------------------------------------------------------------------
setlocal
cd /d "%~dp0"

if not exist "build\classes\tutor\ui\Application.class" (
    echo First run: building the project ...
    call "%~dp0build.bat" || exit /b 1
)

java -cp "build\classes" tutor.ui.Application "%~dp0data" %*

if errorlevel 1 (
    echo.
    echo The application exited with an error.
    pause
)
endlocal
