@echo off
chcp 65001 >nul
title 银行回单识别系统 - 一键启动

echo.
echo ============================================================
echo      银行回单识别系统 - 基于 OCR 与大语言模型
echo      Bank Receipt Recognition System
echo ============================================================
echo.

REM 获取当前目录
set PROJECT_DIR=%~dp0
cd /d %PROJECT_DIR%

REM 创建日志目录
if not exist "logs" mkdir logs

echo [信息] 项目目录: %PROJECT_DIR%
echo.

REM ============================================
REM 步骤 1: 检查 MySQL 数据库
REM ============================================
echo [步骤 1/4] 检查数据库连接...
echo.

REM 尝试连接 MySQL（可选，如果失败会在 Java 启动时报错）
mysql -u root -p123456 -e "SELECT 1" >nul 2>&1
if %errorlevel% neq 0 (
    echo [警告] 无法连接 MySQL，请确保：
    echo        1. MySQL 服务已启动
    echo        2. 用户名密码正确（默认 root/123456）
    echo        3. 已创建数据库（运行 sql/schema.sql）
    echo.
    echo [提示] 首次运行请先执行：mysql -u root -p ^< sql/schema.sql
    echo.
) else (
    echo [OK] MySQL 连接正常
)

REM ============================================
REM 步骤 2: 启动 Python AI 服务
REM ============================================
echo.
echo [步骤 2/4] 启动 Python AI 服务 (OCR + LLM)...
echo [信息] 首次启动模型加载需要 1-3 分钟，请耐心等待
echo.

start "Python AI Service - 端口 8000" cmd /k "cd /d %PROJECT_DIR% && call start-python-service.bat"

REM 等待 Python 服务启动
echo [等待] Python 服务初始化中...
timeout /t 10 /nobreak >nul

REM ============================================
REM 步骤 3: 启动 Java 后端服务
REM ============================================
echo.
echo [步骤 3/4] 启动 Java 后端服务...
echo.

start "Java Backend Service - 端口 8080" cmd /k "cd /d %PROJECT_DIR% && call start-java-service.bat"

REM 等待 Java 服务启动
echo [等待] Java 服务初始化中...
timeout /t 15 /nobreak >nul

REM ============================================
REM 步骤 4: 启动 Vue 前端
REM ============================================
echo.
echo [步骤 4/4] 启动 Vue 前端服务...
echo.

start "Vue Frontend - 端口 3000" cmd /k "cd /d %PROJECT_DIR% && call start-frontend.bat"

REM ============================================
REM 显示服务信息
REM ============================================
echo.
echo ============================================================
echo                     服务启动完成
echo ============================================================
echo   前端界面:     http://localhost:3000
echo   Java API:     http://localhost:8080/api
echo   Python AI:    http://localhost:8000
echo   健康检查:     http://localhost:8000/health
echo ------------------------------------------------------------
echo   [提示] 请等待所有服务窗口显示 "启动成功" 后再使用
echo   [提示] 关闭此窗口不会停止服务，需单独关闭各服务窗口
echo ============================================================
echo.

REM 打开浏览器
echo [信息] 5秒后自动打开浏览器...
timeout /t 5 /nobreak >nul
start http://localhost:3000

echo.
echo 按任意键退出此窗口（服务将继续运行）...
pause >nul
