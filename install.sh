#!/bin/bash
# FastShare 一键安装部署脚本 for Linux/Mac

clear
echo "=============================================="
echo "           FastShare 一键安装脚本"
echo "=============================================="
echo ""

# 检查root权限
if [ "$(id -u)" != "0" ]; then
    echo "[错误] 请使用 root 权限运行此脚本：sudo bash install.sh"
    exit 1
fi

# 系统检测
OS="$(uname)"
ARCH="$(uname -m)"

echo "系统信息：$OS $ARCH"
echo ""

# 检查Docker是否已安装
if command -v docker &> /dev/null; then
    echo "[√] Docker 已安装"
else
    echo "[x] Docker 未安装，开始自动安装 Docker..."
    echo ""
    
    if [ "$OS" = "Linux" ]; then
        # Linux 安装 Docker
        curl -fsSL https://get.docker.com | bash
        systemctl start docker
        systemctl enable docker
    elif [ "$OS" = "Darwin" ]; then
        # Mac 安装 Docker
        echo "检测到 Mac 系统，请手动安装 Docker Desktop"
        echo "下载地址：https://www.docker.com/products/docker-desktop/"
        echo "安装完成后重新运行此脚本"
        exit 1
    fi
    
    if command -v docker &> /dev/null; then
        echo "[√] Docker 安装成功"
    else
        echo "[错误] Docker 安装失败，请手动安装"
        exit 1
    fi
fi

# 检查Docker是否运行
if docker info &> /dev/null; then
    echo "[√] Docker 正在运行"
else
    echo "[x] Docker 未启动，正在启动..."
    if [ "$OS" = "Linux" ]; then
        systemctl start docker
    fi
    
    # 等待Docker启动
    until docker info &> /dev/null; do
        sleep 2
        echo "等待 Docker 启动..."
    done
    echo "[√] Docker 启动成功"
fi

# 检查Docker Compose
if command -v docker-compose &> /dev/null; then
    echo "[√] Docker Compose 已安装"
else
    echo "[x] Docker Compose 未安装，开始自动安装..."
    DOCKER_COMPOSE_VERSION="v2.24.6"
    
    if [ "$OS" = "Linux" ]; then
        curl -SL "https://github.com/docker/compose/releases/download/${DOCKER_COMPOSE_VERSION}/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
        chmod +x /usr/local/bin/docker-compose
    elif [ "$OS" = "Darwin" ]; then
        echo "请在 Docker Desktop 设置中启用 Docker Compose"
        exit 1
    fi
    
    if command -v docker-compose &> /dev/null; then
        echo "[√] Docker Compose 安装成功"
    else
        echo "[错误] Docker Compose 安装失败，请手动安装"
        exit 1
    fi
fi

# 检查Git是否已安装
if command -v git &> /dev/null; then
    echo "[√] Git 已安装"
else
    echo "[x] Git 未安装，开始自动安装 Git..."
    if [ "$OS" = "Linux" ]; then
        if command -v apt &> /dev/null; then
            apt update && apt install -y git
        elif command -v yum &> /dev/null; then
            yum install -y git
        fi
    elif [ "$OS" = "Darwin" ]; then
        brew install git
    fi
    
    if command -v git &> /dev/null; then
        echo "[√] Git 安装成功"
    else
        echo "[警告] Git 安装失败，跳过安装"
    fi
fi

echo ""
echo "=============================================="
echo "             环境检查完成"
echo "=============================================="
echo ""

# 克隆项目（如果当前不是项目目录）
if [ ! -f "docker-compose.yml" ]; then
    echo "正在克隆 FastShare 项目..."
    git clone https://github.com/yourusername/fastshare.git
    cd fastshare
fi

# 检查docker-compose.yml是否存在
if [ ! -f "docker-compose.yml" ]; then
    echo "[错误] 找不到 docker-compose.yml 文件，请确保在项目根目录运行此脚本"
    exit 1
fi

# 创建环境变量文件
if [ ! -f ".env" ]; then
    echo "正在创建环境变量配置文件..."
    cat > .env << EOF
DB_PASSWORD=$(head /dev/urandom | tr -dc A-Za-z0-9 | head -c 16)
REDIS_PASSWORD=$(head /dev/urandom | tr -dc A-Za-z0-9 | head -c 16)
JWT_SECRET=fastshare_prod_secret_$(head /dev/urandom | tr -dc A-Za-z0-9 | head -c 32)
CPOLAR_TOKEN=
EOF
    echo "[√] 环境变量文件创建完成"
fi

echo ""
echo "开始启动 FastShare 服务..."
echo ""

# 启动服务
docker-compose up -d

if [ $? -eq 0 ]; then
    echo ""
    echo "=============================================="
    echo "              部署完成！"
    echo "=============================================="
    echo ""
    echo "访问地址：http://$(curl -s ifconfig.me 2>/dev/null || echo "localhost"):8080"
    echo ""
    echo "服务启动可能需要1-2分钟，请耐心等待"
    echo ""
    echo "常用命令："
    echo "  查看日志：docker-compose logs -f"
    echo "  停止服务：docker-compose down"
    echo "  重启服务：docker-compose restart"
    echo ""
    echo "如果需要配置cpolar公网访问，请编辑 .env 文件中的 CPOLAR_TOKEN"
    echo ""
else
    echo "[错误] 服务启动失败，请检查错误信息"
    exit 1
fi
