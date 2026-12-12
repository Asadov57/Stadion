@echo off
chcp 65001 >nul
cd /d "%~dp0"

echo ========================================================
echo   Mekteb Stadionu Rezervasiya ve Idareetme Sistemi
echo ========================================================
echo.

if not exist "target\school-stadium-reservation-1.0.0.jar" (
    echo JAR fayli tapilmadi, layihe yigilir...
    call mvn "-Djavax.net.ssl.trustStoreType=WINDOWS-ROOT" package -DskipTests
    if errorlevel 1 (
        echo XETA: Layihe yigila bilmedi.
        pause
        exit /b 1
    )
)

set PORT=8080
netstat -ano | findstr ":8080 " | findstr "LISTENING" >nul 2>&1
if %errorlevel%==0 (
    echo Port 8080 artiq mesguldur, tetbiq 8081 portunda ishe salinir...
    set PORT=8081
)

echo.
echo Tetbiq ishe salinir: http://localhost:%PORT%
echo Admin girishi:       http://localhost:%PORT%/#admin
echo Dayandirmaq ucun:    Ctrl + C
echo.

start "" cmd /c "timeout /t 5 /nobreak >nul && start http://localhost:%PORT%"
java -jar "target\school-stadium-reservation-1.0.0.jar" --server.port=%PORT%
pause
