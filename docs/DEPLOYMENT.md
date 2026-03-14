# FastShare 部署文档

## 📋 环境要求
- JDK 17+
- MySQL 8.0+
- Redis 6.0+
- Node.js 18+
- (可选) cpolar 账号（用于公网访问）

## 🚀 快速开始

### 1. 数据库配置
1. 创建数据库：
```sql
CREATE DATABASE fastshare DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 执行数据库脚本：
```bash
mysql -u root -p fastshare < sql/fastshare.sql
```

### 2. 后端配置
1. 修改 `backend/src/main/resources/application.yml` 配置文件：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/fastshare?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=GMT%2B8
    username: root
    password: your_mysql_password
  data:
    redis:
      host: localhost
      port: 6379
      password: your_redis_password

fastshare:
  cpolar:
    auth-token: your_cpolar_auth_token  # 可选，在cpolar官网获取
```

2. 启动后端服务：
```bash
cd backend
mvn spring-boot:run
```

### 3. 前端配置
1. 安装依赖：
```bash
cd frontend
npm install
```

2. 启动前端服务：
```bash
npm run dev
```

3. 访问 http://localhost:5173 即可使用

## 🐳 Docker 部署

### 方式一：一键部署
```bash
# 复制环境变量文件
cp .env.example .env
# 修改 .env 文件中的配置

# 启动服务
docker-compose up -d
```

### 方式二：单独构建镜像
```bash
# 构建镜像
docker build -t fastshare:latest -f docker/Dockerfile .

# 运行容器
docker run -d -p 8080:8080 \
  -e DB_USERNAME=root \
  -e DB_PASSWORD=123456 \
  -e REDIS_PASSWORD= \
  -v /path/to/upload:/data/upload \
  fastshare:latest
```

## 🔧 配置说明

### 核心配置项
| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| `fastshare.file.storage-path` | 文件存储路径 | `./upload/` |
| `fastshare.file.max-size` | 最大文件大小（字节） | 10GB |
| `fastshare.cpolar.enabled` | 是否启用cpolar | `true` |
| `fastshare.cpolar.auth-token` | cpolar认证令牌 | 空 |
| `fastshare.security.jwt-secret` | JWT密钥 | `fastshare_secret_key_2024` |
| `fastshare.security.jwt-expire` | JWT过期时间（毫秒） | 24小时 |

### cpolar配置
1. 访问 [cpolar官网](https://www.cpolar.com/) 注册账号
2. 在个人仪表盘获取Auth Token
3. 配置到application.yml中即可自动实现公网穿透

## 📱 使用说明

### 基本使用
1. 打开网站后，系统会自动为你的设备生成唯一标识
2. 上传文件后，可以获取分享链接和下载码
3. 其他设备可以通过链接和下载码下载文件
4. 可以将常用设备添加到可信列表，无需验证即可访问

### 公网访问
1. 配置cpolar auth token后，系统会自动获取公网地址
2. 在"设置"页面可以查看当前公网访问地址
3. 任何设备都可以通过公网地址访问服务

### 安全功能
- 可信设备白名单机制
- 私有文件密码保护
- IP地理位置识别
- 完整的操作审计日志
- 实时异常登录监控

## 📊 项目亮点

### 技术亮点
1. **Spring Boot 3.x + Java 17**：使用最新技术栈，学习价值高
2. **WebSocket 实时通信**：传输进度、系统通知实时推送
3. **cpolar 自动集成**：一键实现公网访问，无需复杂配置
4. **IP 地理位置解析**：准确显示设备所在位置
5. **大文件断点续传**：支持10GB+大文件上传
6. **文件秒传**：基于MD5哈希实现重复文件秒传

### 功能亮点
1. 跨平台支持：手机、平板、电脑任意设备互传
2. 无需客户端：纯Web界面，打开浏览器即可使用
3. 黑客风格日志面板：实时展示所有操作记录，酷炫实用
4. 流量统计分析：直观展示传输数据统计
5. P2P传输支持：局域网设备直接传输，不消耗服务器带宽

## 🎯 学习要点

### 后端知识点
- Spring Boot 自动配置原理
- Spring Security 认证授权流程
- WebSocket 实时通信实现
- MyBatis-Plus 高级用法
- Redis 缓存实战
- 命令行程序交互（cpolar集成）
- IO流大文件处理
- 全局异常处理
- 自定义过滤器、拦截器

### 前端知识点
- Vue 3 Composition API
- Pinia 状态管理
- Vue Router 路由配置
- Element Plus 组件库使用
- ECharts 数据可视化
- WebSocket 前端集成
- 文件上传下载处理
- 响应式布局实现

## 🔍 常见问题

### Q: 为什么cpolar启动失败？
A: 请检查auth token是否正确，网络是否能访问cpolar官网。如果是国内网络，建议配置国内镜像源。

### Q: 大文件上传失败？
A: 请检查Nginx或服务器的文件上传大小限制，默认支持10GB，如果需要更大可以修改配置。

### Q: 如何实现开机自启动？
A: Linux系统可以配置systemd服务，Windows系统可以添加到开机启动项，使用Docker部署的话配置restart: always即可。

## 📞 技术支持
如有问题，请提交Issue到GitHub仓库。
