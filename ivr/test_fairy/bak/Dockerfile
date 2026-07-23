# IVR自动化测试平台 - Docker镜像
FROM python:3.11-slim

# 设置工作目录
WORKDIR /app

# 设置环境变量
ENV PYTHONPATH=/app
ENV PYTHONUNBUFFERED=1
ENV DEBIAN_FRONTEND=noninteractive

# 安装系统依赖
RUN apt-get update && apt-get install -y \
    build-essential \
    curl \
    git \
    libasound2-dev \
    libffi-dev \
    libssl-dev \
    pkg-config \
    && rm -rf /var/lib/apt/lists/*

# 复制依赖文件
COPY requirements-basic.txt /app/
COPY requirements-full.txt /app/

# 安装Python依赖（基础版本）
RUN pip install --no-cache-dir -r requirements-basic.txt

# 复制项目文件
COPY ../backend /app/backend/
COPY ../frontend /app/frontend/
COPY ddl.sql /app/
COPY .env.example /app/.env

# 创建必要目录
RUN mkdir -p /app/backend/logs /app/backend/recordings

# 设置权限
RUN chmod +x /app/backend/start_production.py

# 暴露端口
EXPOSE 8000 3000

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=5s --retries=3 \
    CMD curl -f http://localhost:8000/api/health || exit 1

# 启动命令
CMD ["python", "/app/backend/start_production.py"]
