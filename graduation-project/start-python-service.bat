@echo off
chcp 65001 >nul
title Python AI Service - 银行回单识别

echo.
echo ============================================================
echo      Python AI 服务 - OCR 与 LLM 模块
echo ============================================================
echo.

REM 获取脚本所在目录
set SCRIPT_DIR=%~dp0
cd /d %SCRIPT_DIR%backend-python

echo [信息] 工作目录: %CD%
echo.

REM 检查 .env 文件
if not exist ".env" (
    echo [警告] .env 文件不存在，从模板创建...
    copy .env.example .env >nul
    echo [OK] 已创建 .env 文件，请根据需要修改配置
    echo.
)

REM 检查虚拟环境
if not exist "venv\Scripts\activate.bat" (
    echo [信息] 创建 Python 虚拟环境...
    python -m venv venv
    if %errorlevel% neq 0 (
        echo [错误] 创建虚拟环境失败
        pause
        exit /b 1
    )
    echo [OK] 虚拟环境创建成功
    echo.
)

echo [信息] 激活虚拟环境...
call venv\Scripts\activate.bat

REM 检查依赖是否已安装
pip show fastapi >nul 2>&1
if %errorlevel% neq 0 (
    echo [信息] 首次运行，安装依赖包（可能需要几分钟）...
    pip install -r requirements.txt
    if %errorlevel% neq 0 (
        echo [错误] 依赖安装失败
        pause
        exit /b 1
    )
    echo [OK] 依赖安装完成
    echo.
)

REM 创建必要目录
if not exist "uploads" mkdir uploads
if not exist "logs" mkdir logs

REM 检查模型文件（支持本地目录或modelscope缓存）
set MODELSCOPE_CACHE=%USERPROFILE%\.cache\modelscope\hub\models\Qwen\Qwen-1_8B-Chat
if exist "%MODELSCOPE_CACHE%\config.json" (
    echo [OK] 已检测到 Qwen-1.8B 模型（modelscope缓存）
) else if exist "models\config.json" (
    echo [OK] 已检测到 Qwen 模型（本地目录）
) else (
    echo.
    echo [警告] 未检测到 Qwen 模型文件！
    echo [提示] 请运行以下命令下载 Qwen-1.8B-Chat 模型：
    echo        pip install modelscope
    echo        modelscope download Qwen/Qwen-1_8B-Chat
    echo.
    echo [注意] 你的显卡只有 4GB 显存，请使用 Qwen-1.8B 模型！
    echo.
)

REM 检查 PaddleOCR 模型文件
set OCR_MODEL_PATH=D:\Environment\paddle_models\ocr
if exist "%OCR_MODEL_PATH%\det" (
    if exist "%OCR_MODEL_PATH%\rec" (
        if exist "%OCR_MODEL_PATH%\cls" (
            echo [OK] 已检测到 PaddleOCR 模型（%OCR_MODEL_PATH%）
        ) else (
            echo [警告] 缺少 PaddleOCR cls 模型目录
        )
    ) else (
        echo [警告] 缺少 PaddleOCR rec 模型目录
    )
) else (
    echo.
    echo [警告] 未检测到 PaddleOCR 模型文件！
    echo [提示] 请确保以下目录存在：
    echo        %OCR_MODEL_PATH%\det
    echo        %OCR_MODEL_PATH%\rec
    echo        %OCR_MODEL_PATH%\cls
    echo.
)

echo.
echo ============================================================
echo   [重要提示]
echo   - 首次启动需加载模型，约需 1-3 分钟
echo   - 显示 "Uvicorn running" 表示启动成功
echo   - 服务地址: http://localhost:5000
echo   - 健康检查: http://localhost:5000/health
echo ============================================================
echo.

echo [启动] 正在启动 FastAPI 服务...
echo.

python -m uvicorn app.main:app --host 0.0.0.0 --port 5000 --log-level info

echo.
echo [信息] 服务已停止
pause
