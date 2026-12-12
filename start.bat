@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo ========================================================
echo   School Stadium Booking and Management System
echo ========================================================
echo.

if not exist "target\school-stadium-reservation-1.0.0.jar" (
    echo JAR file not found. Building the project...
    call mvn "-Djavax.net.ssl.trustStoreType=WINDOWS-ROOT" package -DskipTests
    if errorlevel 1 (
        echo ERROR: Could not build the project.
        pause
        exit /b 1
    )
)

set PORT=8080
netstat -ano | findstr ":8080 " | findstr "LISTENING" >nul 2>&1
if %errorlevel%==0 (
    echo Port 8080 is busy. Starting on port 8081...
    set PORT=8081
)

echo.
echo Starting app:   http://localhost:%PORT%
echo Admin login:    http://localhost:%PORT%/#admin
echo Stop the app:   Ctrl + C
echo.

start "" cmd /c "timeout /t 5 /nobreak >nul && start http://localhost:%PORT%"
java -jar "target\school-stadium-reservation-1.0.0.jar" --server.port=%PORT%
pause
