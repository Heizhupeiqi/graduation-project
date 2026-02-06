@echo off
setlocal
title Java Backend Service - Bank Receipt

echo ============================================
echo   Java Backend Service - Spring Boot
echo ============================================
echo.

REM Get script directory
set SCRIPT_DIR=%~dp0
cd /d "%SCRIPT_DIR%backend-java" || (
    echo ERROR: cannot enter backend-java directory
    pause
    exit /b 1
)

echo Working directory: %CD%
echo.

REM Check Java
where java >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java not found. Please install JDK 17
    pause
    exit /b 1
)

java -version
echo.

REM Check Java version >= 17
REM Get Java major version
for /f "tokens=2 delims==" %%i in ('
    java -XshowSettings:properties -version 2^>^&1 ^| findstr "java.specification.version"
') do (
    set JAVA_VERSION_RAW=%%i
)

REM Remove spaces
set JAVA_VERSION=%JAVA_VERSION_RAW: =%

echo Java version: %JAVA_VERSION%

REM Convert to number and compare
if %JAVA_VERSION% LSS 17 (
    echo ERROR: Java version must be >= 17
    pause
    exit /b 1
)


REM Check Maven
where mvn >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Maven not found
    pause
    exit /b 1
)

echo Maven OK
echo.

REM Build if needed
if not exist "target\bank-receipt-1.0.0.jar" (
    echo Building project...
    mvn clean package -DskipTests
    if %errorlevel% neq 0 (
        echo ERROR: Maven build failed
        pause
        exit /b 1
    )
)

echo.
echo Starting Spring Boot...
echo.

java -Dfile.encoding=UTF-8 -jar target/bank-receipt-1.0.0.jar

echo.
echo Service stopped
pause
