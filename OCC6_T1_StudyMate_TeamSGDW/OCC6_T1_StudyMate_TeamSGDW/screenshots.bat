@echo off
rem ---------------------------------------------------------------------------
rem Regenerates every report screenshot from the running GUI.
rem The screenshots are written to docs\screenshots.
rem ---------------------------------------------------------------------------
setlocal
cd /d "%~dp0"

if not exist "build\classes\tutor\ui\Application.class" (
    call "%~dp0build.bat" || exit /b 1
)

java -cp "build\classes" tutor.tools.ScreenshotTool "%~dp0data" "%~dp0docs\screenshots"
pause
endlocal
