# IVR自动化测试平台

基于FastAPI + Vue.js开发的IVR自动化测试平台，支持IVR测试用例设计、执行集管理和用户管理等功能。

## 功能特性

### 用户认证与管理
- 用户登录/登出
- 密码修改（支持复杂度验证）
- 用户管理（仅管理员）
- 角色权限控制

### IVR用例设计
- 测试用例的增删改查
- 支持拨号、按键、挂断等IVR标准动作
- 测试步骤可视化编辑
- 用例状态管理
- 用例编号自动生成（TCxxxxxx格式）
- 优先级分级（P0/P1/P2）

### IVR用例执行
- 执行集管理
- 批量/单个用例执行
- 实时执行状态监控
- 执行结果统计和历史记录
- 支持执行中断和超时控制
- 等待时间可配置（默认5秒）

### 用户体验优化
- 现代化UI设计
- 零闪烁用户体验
- 测试步骤支持复制操作
- 对话框宽度优化

## 技术架构

### 后端技术栈
- **FastAPI**: 现代化的Python Web框架
- **SQLAlchemy**: ORM框架，支持异步操作
- **MySQL**: 数据库
- **PJSUA2**: SIP协议栈，用于IVR测试
- **Whisper**: OpenAI的语音识别模型
- **JWT**: 用户认证

### 前端技术栈
- **Vue.js 2.7**: 渐进式JavaScript框架
- **Element UI**: Vue.js组件库
- **Axios**: HTTP客户端（通过API模块封装）

### IVR测试核心
- 基于PJSUA2的SIP通信
- Whisper ASR语音识别
- 支持DTMF按键发送
- 音频录制和分析

## 项目结构详解

```
test_fairy/
├── backend/                        # 后端代码目录
│   ├── config/                     # 配置文件目录
│   │   ├── __init__.py
│   │   ├── settings.py             # 应用配置设置
│   │   └── database.py             # 数据库配置和连接管理
│   ├── core/                       # 核心功能模块
│   │   └── ivr_test_controller.py  # IVR测试控制器
│   ├── logs/                       # 日志文件目录
│   │   └── app.log                 # 应用日志
│   ├── models/                     # 数据模型目录
│   │   ├── user.py                 # 用户模型
│   │   ├── test_case.py            # 测试用例模型
│   │   ├── execution.py            # 执行相关模型
│   │   └── config.py               # 配置信息模型
│   ├── routers/                    # API路由目录
│   │   ├── auth.py                 # 认证路由
│   │   ├── users.py                # 用户管理路由
│   │   ├── test_cases.py           # 测试用例路由
│   │   ├── execution_sets.py       # 执行集路由
│   │   ├── execution_history.py    # 执行历史路由
│   │   ├── oss_files.py            # OSS文件路由
│   │   └── configs.py              # 配置管理路由
│   ├── services/                   # 业务服务目录
│   │   ├── execution_engine.py     # 执行引擎服务
│   │   └── oss_file_service.py     # OSS文件服务
│   ├── utils/                      # 工具函数目录
│   │   ├── auth.py                 # 认证工具
│   │   └── logger.py               # 日志工具
│   ├── main.py                     # FastAPI主应用入口
│   ├── requirements.txt            # Python依赖包列表
│   ├── start_development.py        # 开发环境启动脚本
│   └── start_production.py         # 生产环境启动脚本
├── frontend/                       # 前端代码目录
│   ├── js/                         # JavaScript文件目录
│   │   ├── components/             # Vue组件目录
│   │   │   ├── stable-add-cases-dialog.js      # 添加用例对话框
│   │   │   ├── stable-execution-cases-page.js  # 执行用例页面
│   │   │   ├── stable-execution-set-dialog.js  # 执行集对话框
│   │   │   ├── stable-execution-sets-page.js   # 执行集管理页面
│   │   │   ├── stable-ivr-config-page.js       # IVR配置页面
│   │   │   ├── stable-test-case-dialog.js      # 测试用例对话框
│   │   │   ├── stable-test-cases-page.js       # 测试用例页面
│   │   │   ├── stable-user-dialog.js           # 用户对话框
│   │   │   └── stable-users-page.js            # 用户管理页面
│   │   ├── utils/                  # 前端工具函数
│   │   ├── api.js                  # API配置和请求封装
│   │   └── app.js                  # 主应用入口（路由和状态管理）
│   ├── index.html                  # 主页面入口
│   └── start_frontend.py           # 前端启动脚本
├──  database/                      # 数据库脚本目录
│   └── ddl.sql                     # 数据库建表语句
├── README.md                       # 项目说明
└── 项目结构详解.md                   # 本文档
    
```

## 快速启动

### 方式一：一键启动（推荐）
```bash
# 启动完整项目（后端+前端）
python start_project.py
```

### 方式二：分别启动

#### 启动后端（简化模式，无IVR执行引擎）
```bash
cd backend
python start_simple.py
```

#### 启动前端
```bash
cd frontend
python start_frontend.py
# 或者双击 start_frontend.bat (Windows)
```

### 方式三：完整模式（需要安装IVR依赖）

1. 安装IVR依赖：
```bash
pip install pjsua2 openai-whisper
```

2. 启动完整后端：
```bash
cd backend
set ENABLE_IVR_ENGINE=true  # Windows
# 或 export ENABLE_IVR_ENGINE=true  # Linux/Mac
python start.py
```

## 安装部署

### 环境要求
- Python 3.8+
- MySQL 5.7+（可选，用于生产环境）
- Node.js 14+（可选，用于前端开发）

### 基础部署（开发/演示）

1. 安装基础Python依赖：
```bash
cd backend
pip install fastapi uvicorn sqlalchemy aiomysql python-jose passlib pydantic pydantic-settings python-multipart
```

2. 配置数据库（可选）：
```bash
# 如果有MySQL环境，执行DDL脚本创建数据库表
mysql -h your-host -u your-user -p your-database < database/ddl.sql
```

3. 启动服务：
```bash
python start_project.py
```

### 完整部署（生产环境）

1. 安装所有依赖：
```bash
cd backend
pip install -r requirements_00.txt
```

2. 安装IVR测试依赖：
```bash
# PJSUA2需要从PJSIP官网下载源码编译安装
# 具体安装步骤请参考PJSIP官方文档
pip install openai-whisper
```

3. 配置数据库：
```bash
mysql -h your-host -u your-user -p your-database < database/ddl.sql
```

4. 启动完整服务：
```bash
export ENABLE_IVR_ENGINE=true
python start.py
```

### Linux/Debian部署

1. 拷贝项目文件到服务器：
```bash
scp -r test_fairy/ user@server:/opt/
```

2. 在服务器上安装依赖：
```bash
cd /opt/test_fairy/backend
pip install -r requirements_00.txt
```

3. 配置systemd服务：
```bash
# 创建服务文件
sudo nano /etc/systemd/system/test-fairy.service

# 服务文件内容
[Unit]
Description=IVR Test Fairy Service
After=network.target

[Service]
User=www-data
Group=www-data
WorkingDirectory=/opt/test_fairy/backend
Environment="ENABLE_IVR_ENGINE=true"
ExecStart=/usr/bin/python3 start_production.py
Restart=on-failure

[Install]
WantedBy=multi-user.target
```

4. 启动服务：
```bash
sudo systemctl enable test-fairy
sudo systemctl start test-fairy
```

5. 配置Nginx（可选）：
```bash
# 创建Nginx配置
sudo nano /etc/nginx/sites-available/test-fairy

# 配置内容
server {
    listen 80;
    server_name your-domain.com;

    location / {
        root /opt/test_fairy/frontend;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://localhost:8000;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}

# 启用配置
sudo ln -s /etc/nginx/sites-available/test-fairy /etc/nginx/sites-enabled/
sudo systemctl restart nginx
```

## 配置说明

主要配置在 `backend/config/settings.py` 中：

- 数据库连接配置
- JWT密钥配置
- IVR测试配置（SIP服务器信息）
- 文件上传配置

## 使用说明

### 默认账户
- 用户名: `admin`
- 密码: `123@qaz`
- 角色: 管理员

### 基本流程

1. **登录系统**
   - 使用默认管理员账户登录
   - 首次登录建议修改密码

2. **创建测试用例**
   - 点击"测试用例管理"
   - 创建新用例，填写基本信息
   - 添加测试步骤（拨号、按键、挂断等）
   - 保存用例

3. **创建执行集**
   - 点击"执行集管理"
   - 创建新执行集
   - 添加测试用例到执行集

4. **执行测试**
   - 在执行集详情页面
   - 点击"执行"按钮
   - 查看实时执行状态和结果

5. **查看报告**
   - 执行完成后查看结果统计
   - 查看详细执行记录和日志

## 开发指南

### 后端开发
1. 添加新API：在`routers/`目录下创建新路由文件
2. 添加新模型：在`models/`目录下创建新模型文件
3. 添加新服务：在`services/`目录下创建新服务文件

### 前端开发
1. 添加新组件：在`frontend/js/components/`目录下创建新组件
2. 添加新API调用：在`frontend/js/api.js`中添加新方法
3. 添加新路由：在`frontend/js/app.js`中更新路由配置

## 贡献指南

1. Fork项目
2. 创建特性分支 (`git checkout -b feature/amazing-feature`)
3. 提交更改 (`git commit -m 'Add some amazing feature'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 创建Pull Request

## 许可证

本项目采用MIT许可证 - 详见LICENSE文件