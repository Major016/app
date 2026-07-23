# IVR自动化测试平台 - 安装指南

本文档提供详细的安装和部署指南，适用于不同的环境和需求。

## 📋 安装选项

### 🚀 选项1：快速体验（推荐新手）
适用于快速体验和演示，不包含IVR测试功能。

```bash
# 1. 克隆项目
git clone <repository-url>
cd test_fairy

# 2. 安装基础依赖
pip install -r requirements-basic.txt

# 3. 一键启动
python quick_start.py
```

访问 http://localhost:3000，使用 admin/123@qaz 登录。

### 🔧 选项2：完整安装（生产环境）
包含所有功能，支持真实IVR测试。

```bash
# 1. 安装系统依赖
# Ubuntu/Debian:
sudo apt update
sudo apt install build-essential python3-dev mysql-server

# CentOS/RHEL:
sudo yum groupinstall "Development Tools"
sudo yum install python3-devel mysql-server

# 2. 配置数据库
sudo mysql -e "CREATE DATABASE test_fairy CHARACTER SET utf8mb4;"
mysql -u root -p test_fairy < ddl.sql

# 3. 安装Python依赖
pip install -r requirements-full.txt

# 4. 安装IVR依赖（可选）
# 详见下方"IVR功能安装"章节

# 5. 配置环境
cp .env.example backend/.env
# 编辑 backend/.env 文件，设置数据库连接等

# 6. 启动服务
cd backend && python start_production.py
cd frontend && python start_frontend.py
```

### 🐳 选项3：Docker部署
适用于容器化部署和生产环境。

```bash
# 1. 使用Docker Compose
docker-compose up -d

# 2. 或者单独构建
docker build -t ivr-test-platform .
docker run -p 8000:8000 -p 3000:3000 ivr-test-platform
```

## 🔧 详细安装步骤

### 环境要求

#### 系统要求
- **操作系统**: Windows 10+, Ubuntu 18.04+, CentOS 7+, macOS 10.15+
- **Python**: 3.8+ (推荐 3.11)
- **内存**: 最低 4GB，推荐 8GB+
- **磁盘**: 至少 2GB 可用空间

#### 软件依赖
- **MySQL**: 5.7+ 或 8.0+ (生产环境)
- **Git**: 版本控制
- **curl**: HTTP客户端工具

### 步骤1：获取源码

```bash
# 从Git仓库克隆
git clone <repository-url>
cd test_fairy

# 或者下载压缩包并解压
wget <download-url>
unzip test_fairy.zip
cd test_fairy
```

### 步骤2：安装Python依赖

#### 基础安装（仅Web功能）
```bash
pip install -r requirements-basic.txt
```

#### 完整安装（包含所有功能）
```bash
pip install -r requirements-full.txt
```

#### 开发环境安装
```bash
pip install -r requirements.txt
pip install pytest black flake8 mypy
```

### 步骤3：数据库配置

#### MySQL安装和配置

**Ubuntu/Debian:**
```bash
sudo apt update
sudo apt install mysql-server
sudo mysql_secure_installation
```

**CentOS/RHEL:**
```bash
sudo yum install mysql-server
sudo systemctl start mysqld
sudo mysql_secure_installation
```

**Windows:**
下载并安装 MySQL Community Server

#### 创建数据库
```bash
# 登录MySQL
mysql -u root -p

# 创建数据库和用户
CREATE DATABASE test_fairy CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'ivr_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON test_fairy.* TO 'ivr_user'@'localhost';
FLUSH PRIVILEGES;
EXIT;

# 导入表结构
mysql -u ivr_user -p test_fairy < ddl.sql
```

### 步骤4：环境配置

```bash
# 复制配置文件模板
cp .env.example backend/.env

# 编辑配置文件
nano backend/.env
```

关键配置项：
```bash
# 数据库配置
DB_HOST=localhost
DB_USER=ivr_user
DB_PASSWORD=your_password
DB_NAME=test_fairy

# JWT密钥（生产环境必须修改）
SECRET_KEY=your-secret-key-change-in-production

# IVR引擎（可选）
ENABLE_IVR_ENGINE=false
```

### 步骤5：启动服务

#### 开发环境
```bash
# 后端服务
cd backend
python start_development.py

# 前端服务（新终端）
cd frontend
python start_frontend.py
```

#### 生产环境
```bash
# 后端服务
cd backend
python start_production.py

# 前端服务（新终端）
cd frontend
python start_frontend.py
```

#### 一键启动
```bash
python quick_start.py
```

## 🎯 IVR功能安装

IVR测试功能需要额外的依赖包，安装相对复杂。

### PJSUA2安装

PJSUA2是SIP协议栈，需要从源码编译安装。

#### Linux安装
```bash
# 1. 安装编译依赖
# Ubuntu/Debian:
sudo apt install build-essential libasound2-dev libssl-dev

# CentOS/RHEL:
sudo yum groupinstall "Development Tools"
sudo yum install alsa-lib-devel openssl-devel

# 2. 下载PJSIP源码
wget https://www.pjsip.org/release/2.15/pjproject-2.15.tar.gz
tar -xzf pjproject-2.15.tar.gz
cd pjproject-2.15

# 3. 编译安装
./configure --enable-shared
make dep
make
sudo make install

# 4. 安装Python绑定
pip install pjsua2
```

#### Windows安装
1. 下载Visual Studio Community
2. 下载PJSIP源码
3. 使用Visual Studio编译
4. 安装Python绑定

详细步骤请参考PJSIP官方文档。

### 阿里云ASR语音识别配置

阿里云ASR使用WebSocket连接，无需安装额外的Python包，但需要配置访问密钥：

```bash
# 1. 登录阿里云控制台
# 2. 开通智能语音交互服务
# 3. 创建项目并获取AppKey
# 4. 获取AccessKey ID和AccessKey Secret

# 5. 在.env文件中配置
echo "APPKEY=your-asr-appkey" >> backend/.env
echo "ACCESS_KEY_ID=your-access-key-id" >> backend/.env
echo "ACCESS_KEY_SECRET=your-access-key-secret" >> backend/.env
```

**获取ASR配置的步骤：**
1. 访问[阿里云智能语音交互控制台](https://nls-portal.console.aliyun.com/)
2. 创建项目并记录AppKey
3. 在[访问控制RAM](https://ram.console.aliyun.com/)中创建用户并获取AccessKey
4. 为用户授予"AliyunNLSFullAccess"权限

### 启用IVR功能

```bash
# 设置环境变量
export ENABLE_IVR_ENGINE=true

# 或在.env文件中设置
echo "ENABLE_IVR_ENGINE=true" >> backend/.env

# 重启服务
python backend/start_production.py
```

## 🚀 生产环境部署

### Systemd服务配置

```bash
# 创建服务文件
sudo tee /etc/systemd/system/ivr-test.service << EOF
[Unit]
Description=IVR Test Platform
After=network.target mysql.service

[Service]
Type=simple
User=www-data
Group=www-data
WorkingDirectory=/opt/test_fairy/backend
Environment="ENABLE_IVR_ENGINE=true"
Environment="DEBUG=false"
ExecStart=/usr/bin/python3 start_production.py
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
EOF

# 启动服务
sudo systemctl daemon-reload
sudo systemctl enable ivr-test
sudo systemctl start ivr-test

# 检查状态
sudo systemctl status ivr-test
```

### Nginx反向代理

```bash
# 安装Nginx
sudo apt install nginx

# 创建配置文件
sudo cp nginx.conf /etc/nginx/sites-available/ivr-test
sudo ln -s /etc/nginx/sites-available/ivr-test /etc/nginx/sites-enabled/

# 测试配置
sudo nginx -t

# 重启Nginx
sudo systemctl restart nginx
```

### SSL证书配置

```bash
# 使用Let's Encrypt
sudo apt install certbot python3-certbot-nginx

# 获取证书
sudo certbot --nginx -d your-domain.com

# 自动续期
sudo crontab -e
# 添加: 0 12 * * * /usr/bin/certbot renew --quiet
```

## 🔍 故障排除

### 常见问题

#### 1. 数据库连接失败
```bash
# 检查MySQL状态
sudo systemctl status mysql

# 检查端口
netstat -tlnp | grep 3306

# 测试连接
mysql -h localhost -u ivr_user -p test_fairy
```

#### 2. 端口被占用
```bash
# 查看端口占用
netstat -tlnp | grep 8000
netstat -tlnp | grep 3000

# 杀死进程
sudo kill -9 <PID>
```

#### 3. 权限问题
```bash
# 检查文件权限
ls -la backend/
ls -la frontend/

# 修改权限
chmod +x backend/start_production.py
chmod +x frontend/start_frontend.py
```

#### 4. Python包冲突
```bash
# 使用虚拟环境
python -m venv venv
source venv/bin/activate  # Linux/Mac
# 或 venv\Scripts\activate  # Windows

pip install -r requirements-basic.txt
```

#### 5. 阿里云ASR语音识别失败
```bash
# 检查网络连通性
ping nls-gateway.cn-shanghai.aliyuncs.com

# 测试ASR服务连接
curl -X POST https://nls-meta.cn-shanghai.aliyuncs.com/

# 验证AccessKey配置
# 确保在阿里云RAM控制台中为用户授予了"AliyunNLSFullAccess"权限

# 检查AppKey是否正确
# 登录阿里云智能语音交互控制台确认项目AppKey

# 查看ASR相关日志
grep "ASR" backend/logs/app.log
```

### 日志查看

```bash
# 应用日志
tail -f backend/logs/app.log

# 系统服务日志
sudo journalctl -u ivr-test -f

# Nginx日志
sudo tail -f /var/log/nginx/access.log
sudo tail -f /var/log/nginx/error.log
```

## 📞 获取帮助

如果遇到安装问题，请：

1. 查看日志文件获取详细错误信息
2. 检查系统要求和依赖版本
3. 参考故障排除章节
4. 提交Issue到项目仓库
5. 联系技术支持

---

安装完成后，访问 http://localhost:3000 开始使用IVR自动化测试平台！
