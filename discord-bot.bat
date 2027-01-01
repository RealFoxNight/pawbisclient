@echo off
setlocal
title Pawbis - set up Pawbis Bot (Discord)
cd /d "%~dp0"
where node >nul 2>&1 || (echo Node.js is not installed: https://nodejs.org & pause & exit /b 1)
rem Uploads the Pawbis server (Pawbis Bot lives in it), then connects the Discord bot to it.
node tools\server.js --discord %*
set "CODE=%ERRORLEVEL%"
echo.
pause
exit /b %CODE%
