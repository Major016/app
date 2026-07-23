# IVR自动化测试平台

一个基于FastAPI + Vue.js开发的专业IVR（交互式语音应答）自动化测试平台，支持完整的IVR测试用例设计、执行管理和结果分析。

## 🚀 项目特色

### 核心功能
- **🎯 IVR测试用例设计**: 可视化设计拨号、按键、挂断等IVR测试流程
- **⚡ 实时执行监控**: 支持批量/单个用例执行，实时状态监控和进度跟踪
- **📊 执行结果分析**: 详细的执行历史记录、音频回放和ASR语音识别结果
- **👥 用户权限管理**: 基于角色的权限控制，支持管理员和普通用户
- **🔧 配置管理**: SIP服务器配置、主叫号码管理、系统参数配置
- **☁️ 云存储集成**: 集成阿里云OSS存储，支持音频文件在线播放

### 技术亮点
- **真实SIP通信**: 基于PJSUA2协议栈，支持真实的SIP呼叫和DTMF按键
- **云端语音识别**: 集成阿里云ASR实时语音识别服务，高精度识别IVR语音内容
- **现代化架构**: 前后端分离，RESTful API设计，支持高并发
- **零闪烁体验**: 单页应用设计，流畅的用户交互体验
- **容器化部署**: 支持Docker部署，便于生产环境快速部署

## 📋 功能模块详解

### 1. 用户认证与管理
- **安全登录**: JWT Token认证，支持自动续期
- **密码管理**: 复杂度验证、强制修改、安全加密存储
- **角色权限**: 管理员/普通用户角色，细粒度权限控制
- **用户管理**: 用户增删改查、状态管理（在职/离职）

### 2. IVR测试用例设计
- **用例管理**: 支持用例的增删改查，自动生成TCxxxxxx格式编号
- **测试步骤**: 可视化编辑拨号、按键、挂断等IVR标准动作
- **优先级分级**: P0/P1/P2优先级管理，支持按优先级执行
- **用例描述**: 详细的测试前置条件和预期结果描述
- **步骤复制**: 支持测试步骤的快速复制和批量编辑

### 3. 执行集管理
- **执行集创建**: 灵活组合测试用例，创建不同的执行集合
- **批量执行**: 支持整个执行集或选定用例的批量执行
- **实时监控**: 执行状态实时更新，支持执行中断和超时控制
- **进度跟踪**: 可视化进度条显示执行进度和结果统计
- **队列管理**: 智能执行队列，支持并发控制和资源调度

### 4. 执行历史与分析
- **详细记录**: 完整的执行历史记录，包含每个步骤的执行结果
- **音频回放**: 支持录音文件的在线播放和下载
- **ASR识别**: 自动语音识别结果，便于结果验证
- **失败分析**: 详细的失败原因分析和错误日志
- **执行快照**: 保存执行时的用例状态，便于问题追溯

### 5. 配置管理
- **SIP配置**: SIP服务器域名、代理服务器、认证信息配置
- **号码管理**: 主叫号码池管理，支持多号码轮询
- **系统配置**: 执行超时时间、并发数量、录音设置等
- **环境配置**: 支持开发/测试/生产环境的配置切换

## 🏗️ 技术架构

### 后端技术栈
- **Web框架**: FastAPI 0.116.1 - 现代化的Python异步Web框架
- **数据库ORM**: SQLAlchemy 2.0.41 - 支持异步操作的ORM框架
- **数据库**: MySQL 5.7+ - 关系型数据库，支持事务和外键约束
- **认证授权**: python-jose 3.5.0 - JWT Token认证
- **密码加密**: passlib 1.7.4 - 安全的密码哈希
- **SIP协议栈**: PJSUA2 2.15 - 专业的SIP通信库
- **语音识别**: 阿里云ASR - 实时语音识别服务，支持WebSocket连接
- **云存储**: 阿里云OSS + Vault认证 - 安全的云文件存储
- **异步支持**: aiomysql 0.2.0 - 异步MySQL驱动

### 前端技术栈
- **JavaScript框架**: Vue.js 2.7 - 渐进式JavaScript框架
- **UI组件库**: Element UI - 基于Vue的桌面端组件库
- **HTTP客户端**: Axios - Promise based HTTP client
- **图标库**: Font Awesome 6.0 - 丰富的图标资源
- **字体**: Google Fonts Inter - 现代化的字体设计

### 数据库设计
- **用户表**: 用户信息、角色权限、状态管理
- **测试用例表**: 用例基本信息、优先级、状态
- **测试步骤表**: 详细的测试步骤和参数配置
- **执行集表**: 执行集合的管理和状态跟踪
- **执行历史表**: 完整的执行记录和结果分析
- **配置表**: 系统配置参数和SIP设置
- **号码表**: 主叫号码池和认证信息

## 📁 项目结构

```
test_fairy/
├── backend/                        # 后端代码目录
│   ├── config/                     # 配置文件目录
│   │   ├── __init__.py
│   │   ├── settings.py             # 应用配置设置（数据库、JWT、OSS等）
│   │   └── database.py             # 数据库连接和会话管理
│   ├── models/                     # 数据模型目录
│   │   ├── user.py                 # 用户模型（认证、权限）
│   │   ├── test_case.py            # 测试用例模型（用例、步骤）
│   │   ├── execution.py            # 执行相关模型（执行集、历史、结果）
│   │   ├── config.py               # 配置信息模型
│   │   └── caller_number.py        # 主叫号码模型
│   ├── routers/                    # API路由目录
│   │   ├── auth.py                 # 认证路由（登录、密码修改）
│   │   ├── users.py                # 用户管理路由
│   │   ├── test_cases.py           # 测试用例路由
│   │   ├── execution_sets.py       # 执行集路由
│   │   ├── execution_history.py    # 执行历史路由
│   │   ├── oss_files.py            # OSS文件路由
│   │   ├── configs.py              # 配置管理路由
│   │   └── caller_numbers.py       # 号码管理路由
│   ├── services/                   # 业务服务目录
│   │   ├── execution_engine_v1.py  # 执行引擎服务（队列管理、并发控制）
│   │   ├── ivr_test_by_pjsip_v2.py # IVR测试控制器（SIP通信、DTMF）
│   │   ├── oss_file_service.py     # OSS文件服务（上传、下载、认证）
│   │   └── aliyun_asr_client.py    # 阿里云ASR语音识别客户端
│   ├── utils/                      # 工具函数目录
│   │   ├── auth.py                 # 认证工具（JWT、密码加密）
│   │   └── logger.py               # 日志工具
│   ├── logs/                       # 日志文件目录
│   │   └── app.log                 # 应用日志
│   ├── main.py                     # FastAPI主应用入口
│   ├── requirements.txt            # Python依赖包列表
│   ├── start_development.py        # 开发环境启动脚本
│   └── start_production.py         # 生产环境启动脚本
├── frontend/                       # 前端代码目录
│   ├── js/                         # JavaScript文件目录
│   │   ├── components/             # Vue组件目录
│   │   │   ├── stable-test-cases-page.js       # 测试用例管理页面
│   │   │   ├── stable-test-case-dialog.js      # 测试用例编辑对话框
│   │   │   ├── stable-execution-sets-page.js   # 执行集管理页面
│   │   │   ├── stable-execution-set-dialog.js  # 执行集编辑对话框
│   │   │   ├── stable-execution-cases-page.js  # 执行用例页面
│   │   │   ├── stable-add-cases-dialog.js      # 添加用例对话框
│   │   │   ├── stable-users-page.js            # 用户管理页面
│   │   │   ├── stable-user-dialog.js           # 用户编辑对话框
│   │   │   └── stable-ivr-config-page.js       # IVR配置页面
│   │   ├── utils/                  # 前端工具函数
│   │   ├── api.js                  # API配置和请求封装
│   │   └── app.js                  # 主应用入口（路由和状态管理）
│   ├── index.html                  # 主页面入口
│   └── start_frontend.py           # 前端启动脚本
├── ddl.sql                         # 数据库建表语句
├── ASR_CONFIG.md                   # 阿里云ASR配置指南
├── INSTALL.md                      # 详细安装指南
├── quick_start.py                  # 一键启动脚本
├── Dockerfile                      # Docker镜像配置
├── docker-compose.yml              # Docker Compose配置
├── .env.example                    # 环境配置示例
└── README.md                       # 项目说明文档
```

## 🚀 快速开始

### 环境要求
- **Python**: 3.8+ （推荐3.11）
- **MySQL**: 5.7+ 或 8.0+
- **操作系统**: Windows 10+, Linux, macOS
- **内存**: 最低4GB，推荐8GB+
- **磁盘**: 至少2GB可用空间

### 方式一：快速体验（推荐新手）

1. **克隆项目**
```bash
git clone <repository-url>
cd test_fairy
```

2. **安装基础依赖**
```bash
cd backend
pip install fastapi uvicorn sqlalchemy aiomysql python-jose passlib pydantic python-multipart requests
```

3. **一键启动**
```bash
# 启动后端服务（简化模式，无需IVR依赖）
python start_development.py

# 新开终端启动前端
cd ../frontend
python start_frontend.py
```

4. **访问系统**
- 前端地址: http://localhost:3000
- 后端API: http://localhost:8000
- 默认账户: admin / 123@qaz

### 方式二：完整安装（生产环境）

1. **安装所有依赖**
```bash
cd backend
pip install -r requirements_00.txt
```

2. **安装IVR测试依赖**
```bash
# 安装PJSUA2（需要编译，详见下方说明）
# 或使用预编译版本
pip install pjsua2

# 阿里云ASR无需额外安装，使用WebSocket连接
# 需要在.env文件中配置ASR访问密钥
```

3. **配置数据库**
```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE test_fairy CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 导入表结构
mysql -u root -p test_fairy < ddl.sql
```

4. **配置环境变量**
```bash
# 创建.env文件
cat > backend/.env << EOF
# 数据库配置
DB_HOST=localhost
DB_USER=root
DB_PASSWORD=your_password
DB_PORT=3306
DB_NAME=test_fairy

# ASR配置
APPKEY =rMGlYmdFuNvv6MGV
ACCESS_KEY_ID=xxxxxxxxxxxxxxxxxxxxxxxx
ACCESS_KEY_SECRET=xxxxxxxxxxxxxxxxxxxxxxxx

# JWT配置
SECRET_KEY=your-secret-key-change-in-production
ACCESS_TOKEN_EXPIRE_MINUTES=30

# OSS配置（可选）
OSS_BUCKET_NAME=your-bucket
OSS_ENDPOINT=http://oss-cn-beijing.aliyuncs.com
VAULT_URL=http://your-vault-server/

# 阿里云ASR配置
APPKEY=your-asr-appkey
ACCESS_KEY_ID=your-access-key-id
ACCESS_KEY_SECRET=your-access-key-secret

# IVR引擎配置
ENABLE_IVR_ENGINE=true
WORKER_COUNT=2
EOF
```

5. **启动服务**
```bash
# 启动后端
cd backend
python start_production.py

# 启动前端
cd ../frontend
python start_frontend.py
```

### 方式三：Docker部署

```bash
# 构建镜像
docker build -t ivr-test-platform .

# 启动服务
docker-compose up -d
```

## 📖 使用指南

### 基本操作流程

1. **系统登录**
   - 使用默认管理员账户登录：admin / 123@qaz
   - 首次登录建议立即修改密码

2. **配置管理**
   - 进入"配置管理" → "IVR配置"
   - 配置SIP服务器信息（域名、代理、认证）
   - 添加主叫号码到号码池

3. **创建测试用例**
   - 进入"测试用例管理"
   - 点击"新增用例"，填写基本信息
   - 添加测试步骤：
     - **拨号步骤**: 设置主叫号码和被叫号码
     - **按键步骤**: 设置DTMF按键和等待时间
     - **挂断步骤**: 结束通话

4. **创建执行集**
   - 进入"执行集管理"
   - 创建新执行集，添加测试用例
   - 配置执行参数和优先级

5. **执行测试**
   - 在执行集详情页面点击"开始执行"
   - 实时监控执行状态和进度
   - 查看执行结果和音频录音

6. **结果分析**
   - 查看详细的执行历史记录
   - 播放录音文件，验证IVR响应
   - 分析失败原因和优化建议

### 高级功能

#### 批量操作
- 支持批量导入测试用例
- 支持批量执行和批量停止
- 支持测试步骤的批量复制

#### 执行控制
- 支持执行中断和恢复
- 支持超时控制（默认10分钟）
- 支持并发执行控制

#### 结果分析
- 自动语音识别结果对比
- 执行时间统计和性能分析
- 失败率统计和趋势分析

## 🔧 配置说明

### 数据库配置
在`backend/config/settings.py`中配置数据库连接：
```python
DB_HOST = "localhost"
DB_USER = "root" 
DB_PASSWORD = "your_password"
DB_NAME = "test_fairy"
```

### ASR配置
用于ASR语音识别
```python
APPKEY = "rMGlYmdFuNvv6MGV"
ACCESS_KEY_ID = "xxxxxxxxxxxxxxxxxxxxxxxx"
ACCESS_KEY_SECRET = "xxxxxxxxxxxxxxxxxxxxxxxx"
```

### OSS配置
用于音频文件存储：
```python
OSS_BUCKET_NAME = "your-bucket"
OSS_ENDPOINT = "http://oss-cn-beijing.aliyuncs.com"
VAULT_URL = "http://your-vault-server/"
```

### 阿里云ASR配置
用于语音识别服务：
```python
APPKEY = "your-asr-appkey"           # 智能语音交互项目AppKey
ACCESS_KEY_ID = "your-access-key"    # 阿里云AccessKey ID
ACCESS_KEY_SECRET = "your-secret"    # 阿里云AccessKey Secret
```

**获取ASR配置步骤：**
1. 登录[阿里云智能语音交互控制台](https://nls-portal.console.aliyun.com/)
2. 创建项目并获取AppKey
3. 在[RAM控制台](https://ram.console.aliyun.com/)创建用户并获取AccessKey
4. 为用户授予"AliyunNLSFullAccess"权限

## 🛠️ 开发指南

### 后端开发

#### 添加新API
1. 在`models/`目录创建数据模型
2. 在`routers/`目录创建路由文件
3. 在`main.py`中注册路由

#### 添加新服务
1. 在`services/`目录创建服务文件
2. 实现业务逻辑和数据处理
3. 在路由中调用服务

### 前端开发

#### 添加新页面
1. 在`frontend/js/components/`创建组件文件
2. 在`frontend/js/app.js`中注册路由
3. 在`frontend/js/api.js`中添加API调用

#### 组件开发规范
- 使用Vue.js 2.7语法
- 遵循Element UI设计规范
- 保持组件的独立性和可复用性

### 数据库开发

#### 添加新表
1. 在`models/`目录创建模型文件
2. 更新`ddl.sql`文件
3. 创建数据库迁移脚本

## 🚀 部署指南

### 开发环境部署
```bash
# 后端
cd backend
python start_development.py

# 前端  
cd frontend
python start_frontend.py
```

### 生产环境部署

#### Linux/Ubuntu部署
```bash
# 1. 安装依赖
sudo apt update
sudo apt install python3 python3-pip mysql-server nginx

# 2. 配置数据库
sudo mysql -e "CREATE DATABASE test_fairy CHARACTER SET utf8mb4;"
mysql -u root -p test_fairy < ddl.sql

# 3. 安装Python依赖
cd backend
pip3 install -r requirements_00.txt

# 4. 配置systemd服务
sudo tee /etc/systemd/system/ivr-test.service << EOF
[Unit]
Description=IVR Test Platform
After=network.target

[Service]
Type=simple
User=www-data
WorkingDirectory=/opt/test_fairy/backend
Environment=ENABLE_IVR_ENGINE=true
ExecStart=/usr/bin/python3 start_production.py
Restart=always

[Install]
WantedBy=multi-user.target
EOF

# 5. 启动服务
sudo systemctl enable ivr-test
sudo systemctl start ivr-test

# 6. 配置Nginx
sudo tee /etc/nginx/sites-available/ivr-test << EOF
server {
    listen 80;
    server_name your-domain.com;
    
    location / {
        root /opt/test_fairy/frontend;
        index index.html;
        try_files \$uri \$uri/ /index.html;
    }
    
    location /api/ {
        proxy_pass http://localhost:8000;
        proxy_set_header Host \$host;
        proxy_set_header X-Real-IP \$remote_addr;
    }
}
EOF

sudo ln -s /etc/nginx/sites-available/ivr-test /etc/nginx/sites-enabled/
sudo systemctl restart nginx
```

#### Docker部署

```dockerfile
# Dockerfile
FROM python:3.11-slim

WORKDIR /app
COPY ../backend ./backend/
COPY ../frontend ./frontend/

RUN pip install -r backend/requirements_00.txt

EXPOSE 8000 3000

CMD ["python", "backend/start_production.py"]
```

```yaml
# docker-compose.yml
version: '3.8'
services:
  app:
    build: .
    ports:
      - "8000:8000"
      - "3000:3000"
    environment:
      - DB_HOST=mysql
      - ENABLE_IVR_ENGINE=true
    depends_on:
      - mysql
      
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: password
      MYSQL_DATABASE: test_fairy
    volumes:
      - mysql_data:/var/lib/mysql
      - ./ddl.sql:/docker-entrypoint-initdb.d/init.sql

volumes:
  mysql_data:
```

## 🔍 故障排除

### 常见问题

#### 1. 数据库连接失败
```bash
# 检查MySQL服务状态
sudo systemctl status mysql

# 检查数据库配置
mysql -u root -p -e "SHOW DATABASES;"

# 检查用户权限
mysql -u root -p -e "SHOW GRANTS FOR 'your_user'@'localhost';"
```

#### 2. PJSUA2安装失败
```bash
# Ubuntu/Debian
sudo apt install build-essential libasound2-dev

# CentOS/RHEL  
sudo yum groupinstall "Development Tools"
sudo yum install alsa-lib-devel

# 从源码编译PJSIP
wget https://www.pjsip.org/release/2.15/pjproject-2.15.tar.gz
tar -xzf pjproject-2.15.tar.gz
cd pjproject-2.15
./configure --enable-shared
make dep && make
sudo make install
```

#### 3. 前端访问404
```bash
# 检查前端服务状态
ps aux | grep python | grep start_frontend

# 检查端口占用
netstat -tlnp | grep 3000

# 重启前端服务
cd frontend
python start_frontend.py
```

#### 4. IVR执行失败
```bash
# 检查SIP配置
curl -X GET http://localhost:8000/api/configs

# 检查网络连通性
telnet your-sip-server 5060

# 查看执行日志
tail -f backend/logs/app.log
```

### 日志分析

#### 后端日志
```bash
# 查看应用日志
tail -f backend/logs/app.log

# 查看错误日志
grep ERROR backend/logs/app.log

# 查看执行日志
grep "execution" backend/logs/app.log
```

#### 系统日志
```bash
# 查看systemd服务日志
sudo journalctl -u ivr-test -f

# 查看Nginx日志
sudo tail -f /var/log/nginx/access.log
sudo tail -f /var/log/nginx/error.log
```

## 📊 性能优化

### 数据库优化
- 添加适当的索引
- 定期清理历史数据
- 使用连接池管理数据库连接

### 应用优化
- 启用异步处理
- 使用缓存减少数据库查询
- 优化执行队列管理

### 系统优化
- 调整系统参数
- 监控资源使用情况
- 配置负载均衡

## 🤝 贡献指南

### 开发流程
1. Fork项目到个人仓库
2. 创建功能分支：`git checkout -b feature/new-feature`
3. 提交代码：`git commit -m 'Add new feature'`
4. 推送分支：`git push origin feature/new-feature`
5. 创建Pull Request

### 代码规范
- 遵循PEP 8 Python代码规范
- 使用有意义的变量和函数名
- 添加必要的注释和文档
- 编写单元测试

### 提交规范
- feat: 新功能
- fix: 修复bug
- docs: 文档更新
- style: 代码格式调整
- refactor: 代码重构
- test: 测试相关
- chore: 构建过程或辅助工具的变动

## 📄 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件

## 📞 技术支持

如有问题或建议，请通过以下方式联系：

- 提交Issue: [GitHub Issues](https://github.com/your-repo/issues)
- 邮箱: support@yourcompany.com
- 文档: [在线文档](https://docs.yourcompany.com)

---

**IVR自动化测试平台** - 让IVR测试更简单、更高效！ 🎉
