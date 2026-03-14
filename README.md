# FastShare - 跨设备高速文件传输平台

## 🎯 项目介绍
一个功能强大、安全可靠的跨设备文件传输工具，支持多设备间高速文件传输，集成cpolar实现公网访问，拥有实时日志监控、可信设备管理、流量统计等功能。

## ✨ 功能特性
- 🚀 高速文件上传下载，支持大文件断点续传
- 📱 多设备支持：手机、平板、电脑跨平台互传
- 🔐 可信设备认证，白名单机制保障安全
- 🌐 自动集成cpolar，一键实现公网访问
- 📊 实时监控面板，炫酷黑客风格日志展示
- 📍 IP定位功能，显示设备地理位置
- 📈 流量统计图表，直观展示传输情况
- 🔌 WebSocket实时通知，传输进度实时同步

## 🛠️ 技术栈
### 后端
- Java 17 + Spring Boot 3.x
- Spring MVC + Spring Security
- WebSocket 实时通信
- MyBatis-Plus + MySQL
- Redis 缓存 + 会话管理
- 命令行交互 + cpolar集成
- IP2Region 地理位置解析

### 前端
- Vue 3 + Vite
- Element Plus 组件库
- ECharts 图表库
- Socket.IO-Client 实时通信

## 📁 项目结构
```
FastShare/
├── backend/          # 后端Spring Boot项目
├── frontend/         # 前端Vue3项目
├── sql/              # 数据库脚本
├── docker/           # Docker部署配置
├── docs/             # 项目文档
└── README.md         # 项目说明
```

## 🚀 快速开始

### 🪟 Windows 一键部署（推荐）
**零配置，开箱即用**，直接以管理员身份运行项目根目录下的 `install.bat` 脚本，自动安装所有依赖并启动服务：
```batch
# 右键点击 install.bat，选择"以管理员身份运行"
```
脚本会自动安装Docker、Git等依赖，完成后直接访问 http://localhost:8080 即可使用。

### 🐧 Linux/Mac 一键部署
```bash
# 以root权限运行
sudo bash install.sh
```

### 👨‍💻 开发环境启动
#### 方式一：一键启动脚本
Windows系统直接运行 `start-dev.bat`，自动检测并启动所有服务：
```batch
start-dev.bat
```

#### 方式二：手动启动
**环境要求**：
- JDK 17+
- MySQL 8.0+
- Redis 6.0+
- Node.js 18+

**部署步骤**：
1. 执行sql目录下的数据库脚本：
```sql
source sql/fastshare.sql
```

2. 修改后端配置文件 `backend/src/main/resources/application.yml`，配置数据库和Redis连接信息

3. 启动后端服务：
```bash
cd backend
mvn spring-boot:run
```

4. 启动前端服务：
```bash
cd frontend
npm install
npm run dev
```

5. 访问 http://localhost:5173 即可使用

## 🎮 使用演示

### 主要功能界面
- **文件传输**：拖拽上传，支持10GB+大文件，秒传功能
- **设备管理**：查看所有连接设备，设置可信设备白名单
- **实时日志**：黑客风格控制面板，实时显示所有操作记录
- **公网访问**：自动集成cpolar，一键生成公网访问地址
- **流量统计**：可视化展示文件传输统计数据

### 核心特性演示
1. **跨设备互传**：手机扫码即可向电脑传输文件，无需安装APP
2. **安全可靠**：可信设备认证 + IP地理位置识别，异常操作实时告警
3. **离线可用**：局域网内无需联网也可使用
4. **自动清理**：过期文件自动清理，节省存储空间

## 📊 项目亮点
### 为什么这个项目值得你学习？
1. **技术栈全面**：覆盖JavaWeb所有核心知识点，从基础到进阶
2. **功能新颖**：不同于普通的管理系统，实用性强，场景贴近生活
3. **代码规范**：严格遵循阿里巴巴Java开发规范，结构清晰，注释完善
4. **部署简单**：一键部署脚本，零配置即可运行
5. **开源友好**：完善的文档和教程，适合作为学习项目和开源作品

## 🌟 Star History
如果这个项目对你有帮助，欢迎点个Star支持一下！

## 📝 开源协议
MIT License
