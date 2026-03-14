@echo off
chcp 65001 >nul
title FastShare 一键安装部署脚本

echo ==============================================
echo            FastShare 一键安装脚本
echo ==============================================
echo.

:: 检查管理员权限
fltmc >nul 2>&1 || (
    echo [错误] 请以管理员身份运行此脚本！
    pause
    exit /b 1
)

:: 检查是否已安装Docker
docker --version >nul 2>&1
if %errorlevel% equ 0 (
    echo [√] Docker 已安装
    goto :check_docker_running
)

echo [x] Docker 未安装，开始自动安装 Docker Desktop...
echo.
echo 正在下载 Docker Desktop 安装包...
powershell -Command "Invoke-WebRequest -Uri 'https://desktop.docker.com/win/main/amd64/Docker Desktop Installer.exe' -OutFile 'DockerDesktopInstaller.exe'"

if exist DockerDesktopInstaller.exe (
    echo 正在安装 Docker Desktop，请稍候...
    start /wait DockerDesktopInstaller.exe install --quiet
    del DockerDesktopInstaller.exe
    echo [√] Docker Desktop 安装完成
    echo.
    echo 请重启电脑后重新运行此脚本，Docker需要重启才能生效！
    pause
    exit /b 0
) else (
    echo [错误] Docker 安装包下载失败，请手动安装 Docker Desktop
    echo 下载地址：https://www.docker.com/products/docker-desktop/
    pause
    exit /b 1
)

:check_docker_running
docker info >nul 2>&1
if %errorlevel% equ 0 (
    echo [√] Docker 正在运行
) else (
    echo [x] Docker 未启动，正在启动 Docker Desktop...
    start "" "C:\Program Files\Docker\Docker\Docker Desktop.exe"
    echo 等待 Docker 启动...
    :wait_docker
    timeout /t 5 /nobreak >nul
    docker info >nul 2>&1
    if %errorlevel% neq 0 goto wait_docker
    echo [√] Docker 启动成功
)

:: 检查是否已安装Git
git --version >nul 2>&1
if %errorlevel% equ 0 (
    echo [√] Git 已安装
) else (
    echo [x] Git 未安装，开始自动安装 Git...
    powershell -Command "Invoke-WebRequest -Uri 'https://github.com/git-for-windows/git/releases/download/v2.44.0.windows.1/Git-2.44.0-64-bit.exe' -OutFile 'GitInstaller.exe'"
    if exist GitInstaller.exe (
        echo 正在安装 Git，请稍候...
        start /wait GitInstaller.exe /verysilent /norestart
        del GitInstaller.exe
        echo [√] Git 安装完成
        :: 刷新环境变量
        set "PATH=%PATH%;C:\Program Files\Git\bin"
    ) else (
        echo [警告] Git 安装包下载失败，跳过安装
    )
)

echo.
echo ==============================================
echo              环境检查完成
echo ==============================================
echo.

:: 克隆项目（如果当前不是项目目录）
if not exist "docker-compose.yml" (
    echo 正在克隆 FastShare 项目...
    git clone https://github.com/yourusername/fastshare.git
    cd fastshare
)

:: 检查docker-compose.yml是否存在
if not exist "docker-compose.yml" (
    echo [错误] 找不到 docker-compose.yml 文件，请确保在项目根目录运行此脚本
    pause
    exit /b 1
)

:: 创建环境变量文件
if not exist ".env" (
    echo 正在创建环境变量配置文件...
    echo DB_PASSWORD=123456> .env
    echo REDIS_PASSWORD=>> .env
    echo JWT_SECRET=fastshare_prod_secret_%random%%random%>> .env
    echo CPOLAR_TOKEN=>> .env
    echo [√] 环境变量文件创建完成
)

echo.
echo 开始启动 FastShare 服务...
echo.

:: 启动服务
docker-compose up -d

if %errorlevel% equ 0 (
    echo.
    echo ==============================================
    echo              部署完成！
    echo ==============================================
    echo.
    echo 访问地址：http://localhost:8080
    echo.
    echo 服务启动可能需要1-2分钟，请耐心等待
    echo.
    echo 常用命令：
    echo   查看日志：docker-compose logs -f
    echo   停止服务：docker-compose down
    echo   重启服务：docker-compose restart
    echo.
    echo 如果需要配置cpolar公网访问，请编辑 .env 文件中的 CPOLAR_TOKEN
    echo.
) else (
    echo [错误] 服务启动失败，请检查错误信息
)

pause
