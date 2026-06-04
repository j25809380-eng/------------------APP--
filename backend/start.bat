@echo off
chcp 65001 >nul
echo.
echo ╔══════════════════════════════════════════════╗
echo ║   体育场馆预约系统 - 后端启动脚本           ║
echo ╚══════════════════════════════════════════════╝
echo.
cd /d "%~dp0"
echo [1/2] 检查依赖...
if not exist "node_modules" (
    echo 正在安装依赖...
    call npm install
)
echo [2/2] 启动后端服务...
echo.
node server.js
pause
