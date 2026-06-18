@echo off
chcp 65001 >nul 2>&1
title AI智能商城 - 一键启动

echo ========================================
echo       AI智能商城 - 一键启动脚本
echo ========================================
echo.

cd /d "%~dp0"

:: 检查后端目录
if not exist "backend" (
    echo [错误] 未找到 backend 目录
    pause
    exit /b 1
)

:: 检查前端目录
if not exist "frontend" (
    echo [错误] 未找到 frontend 目录
    pause
    exit /b 1
)

:: 检查商家端目录
if not exist "merchant" (
    echo [错误] 未找到 merchant 目录
    pause
    exit /b 1
)

echo [1/3] 启动后端服务 (端口: 8080)...
start "AI商城-后端" cmd /k "cd backend && mvn clean package -DskipTests -q && java -jar target\ai-mall.jar"
timeout /t 15 /nobreak >nul

echo [2/3] 启动前端服务 (端口: 3000)...
start "AI商城-前端" cmd /k "cd frontend && npm run dev"
timeout /t 8 /nobreak >nul

echo [3/3] 启动商家端服务 (端口: 3001)...
start "AI商城-商家端" cmd /k "cd merchant && npm run dev"
timeout /t 5 /nobreak >nul

echo.
echo ========================================
echo   启动完成！
echo   前端地址: http://localhost:3000
echo   商家端地址: http://localhost:3001
echo   后端地址: http://localhost:8080/api
echo ========================================
echo.
echo 按任意键打开浏览器访问首页...
pause >nul
start http://localhost:3000
