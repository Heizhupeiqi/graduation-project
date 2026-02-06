@echo off
chcp 65001 >nul
title C盘空间清理工具

echo.
echo ========================================
echo     C盘空间清理工具
echo ========================================
echo.

echo 正在扫描可清理的内容...
echo.

REM 检查 pip 缓存
set "PIP_CACHE=C:\Users\罗培棋\AppData\Local\pip\Cache"
if exist "%PIP_CACHE%" (
    echo [1] pip 缓存目录: %PIP_CACHE%
    for /f "tokens=3" %%a in ('dir "%PIP_CACHE%" /s /-c 2^>nul ^| find "个文件"') do set PIP_SIZE=%%a
    echo     大小: %PIP_SIZE% 字节
) else (
    echo [1] pip 缓存: 不存在
)
echo.

REM 检查 modelscope 缓存（LLM模型）
set "MODELSCOPE_CACHE=C:\Users\罗培棋\.cache\modelscope"
if exist "%MODELSCOPE_CACHE%" (
    echo [2] ModelScope 缓存（LLM模型）: %MODELSCOPE_CACHE%
    echo     约 3.5 GB
    echo     注意: 删除后需重新下载 Qwen-1.8B 模型
) else (
    echo [2] ModelScope 缓存: 不存在
)
echo.

REM 检查 huggingface 缓存
set "HF_CACHE=C:\Users\罗培棋\.cache\huggingface"
if exist "%HF_CACHE%" (
    echo [3] Huggingface 缓存: %HF_CACHE%
    echo     约 0.27 MB
) else (
    echo [3] Huggingface 缓存: 不存在
)
echo.

REM 检查临时文件
set "TEMP_DIR=%TEMP%"
if exist "%TEMP_DIR%" (
    echo [4] Windows 临时文件: %TEMP_DIR%
    echo     建议使用系统磁盘清理工具
)
echo.

REM 检查 Python 临时编译文件
echo [5] Python __pycache__ 缓存文件
echo     项目目录中的临时编译文件
echo.

echo ========================================
echo     清理选项
echo ========================================
echo.
echo 请选择要清理的内容（可多选）：
echo.
echo [1] 清理 pip 缓存（可安全删除）
echo [2] 清理 Python __pycache__ 文件（可安全删除）
echo [3] 清理 Huggingface 缓存（可安全删除）
echo [4] 清理 ModelScope 缓存（删除后需重新下载 LLM 模型！）
echo [A] 清理全部（除了 ModelScope）
echo [Q] 退出
echo.
set /p choice="请输入选项: "

if /i "%choice%"=="1" goto cleanup_pip
if /i "%choice%"=="2" goto cleanup_pycache
if /i "%choice%"=="3" goto cleanup_huggingface
if /i "%choice%"=="4" goto cleanup_modelscope
if /i "%choice%"=="A" goto cleanup_all
if /i "%choice%"=="Q" goto end
goto end

:cleanup_pip
echo.
echo [清理] 清理 pip 缓存...
if exist "%PIP_CACHE%" (
    rd /s /q "%PIP_CACHE%" 2>nul
    echo ✓ pip 缓存已清理
) else (
    echo - pip 缓存不存在
)
goto ask_continue

:cleanup_pycache
echo.
echo [清理] 清理 Python __pycache__ 文件...
cd /d "%~dp0"
for /d /r . %%d in (__pycache__) do @if exist "%%d" rd /s /q "%%d" 2>nul
for /r . %%f in (*.pyc) do @if exist "%%f" del /q "%%f" 2>nul
echo ✓ Python 缓存文件已清理
goto ask_continue

:cleanup_huggingface
echo.
echo [清理] 清理 Huggingface 缓存...
if exist "%HF_CACHE%" (
    rd /s /q "%HF_CACHE%" 2>nul
    echo ✓ Huggingface 缓存已清理
) else (
    echo - Huggingface 缓存不存在
)
goto ask_continue

:cleanup_modelscope
echo.
echo [警告] 你确定要删除 ModelScope 缓存吗？
echo 这将删除约 3.5GB 的 Qwen-1.8B 模型文件
echo 删除后需要重新下载模型（约需 10-30 分钟）
echo.
set /p confirm="确认删除？(Y/N): "
if /i not "%confirm%"=="Y" goto ask_continue
echo.
echo [清理] 清理 ModelScope 缓存...
if exist "%MODELSCOPE_CACHE%" (
    rd /s /q "%MODELSCOPE_CACHE%" 2>nul
    echo ✓ ModelScope 缓存已清理
    echo ! 记得重新下载模型: pip install modelscope && modelscope download Qwen/Qwen-1_8B-Chat
) else (
    echo - ModelScope 缓存不存在
)
goto ask_continue

:cleanup_all
echo.
echo [清理] 清理全部安全内容...
if exist "%PIP_CACHE%" rd /s /q "%PIP_CACHE%" 2>nul && echo ✓ pip 缓存已清理
cd /d "%~dp0"
for /d /r . %%d in (__pycache__) do @if exist "%%d" rd /s /q "%%d" 2>nul
for /r . %%f in (*.pyc) do @if exist "%%f" del /q "%%f" 2>nul
echo ✓ Python 缓存文件已清理
if exist "%HF_CACHE%" rd /s /q "%HF_CACHE%" 2>nul && echo ✓ Huggingface 缓存已清理
echo.
echo ✓ 清理完成！
goto ask_continue

:ask_continue
echo.
set /p continue="继续清理其他内容？(Y/N): "
if /i "%continue%"=="Y" (
    echo.
    goto cleanup_all
)
goto end

:end
echo.
echo ========================================
echo     清理完成
echo ========================================
echo.
pause