@echo off
chcp 65001 >nul
echo.
echo ============================================
echo   银行回单识别系统 - 停止所有服务
echo ============================================
echo.

echo [1/3] 停止 Python 服务...
taskkill /f /im python.exe /fi "WINDOWTITLE eq Python AI Service*" >nul 2>&1
for /f "tokens=5" %%a in ('netstat -aon ^| findstr ":8000"') do taskkill /f /pid %%a >nul 2>&1
echo [√] Python 服务已停止

echo.
echo [2/3] 停止 Java 服务...
for /f "tokens=5" %%a in ('netstat -aon ^| findstr ":8080"') do taskkill /f /pid %%a >nul 2>&1
echo [√] Java 服务已停止

echo.
echo [3/3] 停止前端服务...
for /f "tokens=5" %%a in ('netstat -aon ^| findstr ":3000"') do taskkill /f /pid %%a >nul 2>&1
echo [√] 前端服务已停止

echo.
echo ============================================
echo   所有服务已停止
echo ============================================
echo.
pause
