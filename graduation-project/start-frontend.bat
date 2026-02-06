@echo off
chcp 65001 >nul
title Vue Frontend - 银行回单识别

echo.
echo ============================================================
echo      Vue 前端服务
echo ============================================================
echo.

REM 获取脚本所在目录
set SCRIPT_DIR=%~dp0
cd /d %SCRIPT_DIR%frontend-vue

echo [信息] 工作目录: %CD%
echo.

REM 检查 Node.js
where node >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] Node.js 未安装
    pause
    exit /b 1
)
for /f %%i in ('node --version') do echo [OK] Node.js 版本: %%i

REM 检查 npm
where npm >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] npm 未安装
    pause
    exit /b 1
)
for /f %%i in ('npm --version') do echo [OK] npm 版本: %%i
echo.

REM 检查依赖是否已安装
if not exist "node_modules" (
    echo [信息] 首次运行，安装依赖包...
    npm install
    if %errorlevel% neq 0 (
        echo [错误] 依赖安装失败
        pause
        exit /b 1
    )
    echo [OK] 依赖安装完成
    echo.
)

echo ============================================================
echo   [提示]
echo   - 前端地址: http://localhost:3000
echo   - 显示 "Local: http://localhost:3000" 表示启动成功
echo   - 按 Ctrl+C 停止服务
echo ============================================================
echo.

echo [启动] 正在启动 Vite 开发服务器...
echo.

npm run dev

echo.
echo [信息] 服务已停止
pause
