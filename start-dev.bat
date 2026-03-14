@echo off
chcp 65001 >nul
title FastShare 开发环境启动脚本

echo ==============================================
echo        FastShare 开发环境一键启动
echo ==============================================
echo.

:: 检查JDK17
java -version 2>&1 | findstr "17" >nul
if %errorlevel% equ 0 (
    echo [√] JDK 17 已安装
) else (
    echo [x] 未检测到 JDK 17，请安装 JDK 17 后重试
    pause
    exit /b 1
)

:: 检查Maven
mvn -version >nul 2>&1
if %errorlevel% equ 0 (
    echo [√] Maven 已安装
) else (
    echo [x] 未检测到 Maven，请安装 Maven 后重试
    pause
    exit /b 1
)

:: 检查Node.js
node -v >nul 2>&1
if %errorlevel% equ 0 (
    echo [√] Node.js 已安装
) else (
    echo [x] 未检测到 Node.js，请安装 Node.js 18+ 后重试
    pause
    exit /b 1
)

:: 检查MySQL
echo.
echo 检查 MySQL 服务...
sc query MySQL80 | find "RUNNING" >nul
if %errorlevel% equ 0 (
    echo [√] MySQL 正在运行
) else (
    echo [x] MySQL 未启动，正在尝试启动...
    net start MySQL80
    if %errorlevel% neq 0 (
        echo [错误] 启动 MySQL 失败，请手动启动 MySQL 服务
        pause
        exit /b 1
    )
    echo [√] MySQL 启动成功
)

:: 检查Redis
echo.
echo 检查 Redis 服务...
sc query Redis | find "RUNNING" >nul
if %errorlevel% equ 0 (
    echo [√] Redis 正在运行
) else (
    echo [x] Redis 未启动，正在尝试启动...
    net start Redis
    if %errorlevel% neq 0 (
        echo [错误] 启动 Redis 失败，请手动启动 Redis 服务
        pause
        exit /b 1
    )
    echo [√] Redis 启动成功
)

echo.
echo ==============================================
echo             环境检查完成
echo ==============================================
echo.

:: 安装前端依赖
if not exist "frontend\node_modules" (
    echo 正在安装前端依赖...
    cd frontend
    npm install
    cd ..
    echo [√] 前端依赖安装完成
)

:: 启动后端服务
echo.
echo 正在启动后端服务...
start "FastShare 后端" cmd /k "cd backend && mvn spring-boot:run"

:: 等待后端启动
echo 等待后端服务启动...
timeout /t 10 /nobreak >nul

:: 启动前端服务
echo 正在启动前端服务...
start "FastShare 前端" cmd /k "cd frontend && npm run dev"

echo.
echo ==============================================
echo              启动完成！
echo ==============================================
echo.
echo 前端访问地址：http://localhost:5173
echo 后端接口地址：http://localhost:8080
echo.
echo 请稍等片刻，服务完全启动后即可访问
echo.
pause
