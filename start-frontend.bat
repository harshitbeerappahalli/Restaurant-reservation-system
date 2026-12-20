@echo off
cd /d "%~dp0frontend"
if not exist "node_modules" (
    echo Installing Angular dependencies for the first time...
    call npm install
)
echo Starting Angular development server at http://localhost:4200 ...
call npm start
pause
