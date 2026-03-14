# 多阶段构建Dockerfile
# 构建后端
FROM maven:3.9.6-eclipse-temurin-17 AS backend-builder
WORKDIR /app
COPY ../backend/pom.xml .
RUN mvn dependency:go-offline
COPY ../backend/src ./src
RUN mvn package -DskipTests

# 构建前端
FROM node:20-alpine AS frontend-builder
WORKDIR /app
COPY ../frontend/package*.json ./
RUN npm install
COPY ../frontend .
RUN npm run build

# 最终镜像
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# 安装必要的工具
RUN apk add --no-cache curl bash

# 复制后端jar包
COPY --from=backend-builder /app/target/fastshare-backend-*.jar app.jar

# 复制前端静态资源
COPY --from=frontend-builder /app/dist ./static

# 创建上传目录
RUN mkdir -p /data/upload

# 暴露端口
EXPOSE 8080

# 启动命令
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=prod"]
