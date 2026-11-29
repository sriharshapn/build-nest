@echo off
setlocal

echo ===================================================
echo   Build Nest - Starting Backend ^& Frontend
echo ===================================================

if "%DB_USERNAME%"=="" set DB_USERNAME=root
if "%DB_PASSWORD%"=="" (
    set /p DB_PASSWORD=Enter your local MySQL password for user '%DB_USERNAME%': 
)

echo [1/3] Building Spring Boot backend JAR...
cd /d "%~dp0backend"
if exist "%USERPROFILE%\.m2\maven\apache-maven-3.9.9\bin\mvn.cmd" (
    call "%USERPROFILE%\.m2\maven\apache-maven-3.9.9\bin\mvn.cmd" clean package -DskipTests
) else (
    call mvn clean package -DskipTests
)
if errorlevel 1 (
    echo [ERROR] Maven build failed. Ensure Java 21+ and Maven are installed.
    pause
    exit /b 1
)

echo [2/3] Starting Spring Boot backend on http://localhost:8080 ...
start "BuildNest Backend (8080)" /D "%~dp0backend" cmd /k java -jar target\homebuild-backend-1.0.0.jar

echo Waiting for backend to initialize...
powershell -NoProfile -Command "Start-Sleep -Seconds 10"

echo [3/3] Starting Roomwright Flask frontend on http://127.0.0.1:5000 ...
start "BuildNest Frontend (5000)" /D "%~dp0homedesign" cmd /k python app.py

echo ===================================================
echo   Servers started!
echo   Backend : http://localhost:8080
echo   Frontend: http://127.0.0.1:5000
echo   To stop both servers, run stop-servers.bat
echo ===================================================
endlocal
