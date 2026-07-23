# HTestAI - 聊天系统API

这是一个基于Django REST Framework的聊天系统API，提供了完整的会话管理、消息记录和附件管理功能。

## 功能特性

- ✅ 完整的CRUD操作（增删改查）
- ✅ 软删除支持
- ✅ 高级过滤和排序功能
- ✅ 分页支持
- ✅ 自动时间戳和用户追踪
- ✅ 完整的API文档

## 数据表结构

### 1. 会话信息表 (chat_conversation_session)
- 用户会话的基本信息
- 支持按用户ID、用户名称、模型名称过滤
- 支持按创建时间、更新时间排序

### 2. 对话消息记录表 (chat_conversation_message)
- 存储用户和AI的对话消息
- 支持按会话ID、角色过滤
- 记录token使用量

### 3. 对话附件记录表 (chat_conversation_attachment)
- 管理对话中的附件文件
- 支持文件类型过滤
- 存储文件解析后的内容

## 快速开始

### 1. 环境准备

```bash
# 克隆项目
git clone <repository-url>
cd htestai

# 创建虚拟环境
python -m venv venv
source venv/bin/activate  # Linux/Mac
# 或
venv\Scripts\activate  # Windows

# 安装依赖
pip install -r requirements.txt
```

### 2. 数据库配置

在 `htestai/settings.py` 中配置MySQL数据库：

```python
DATABASES = {
    'default': {
        'ENGINE': 'django.db.backends.mysql',
        'NAME': 'htestai',
        'USER': 'root',
        'PASSWORD': 'your_password',
        'HOST': 'localhost',
        'PORT': '3306',
        'OPTIONS': {
            'charset': 'utf8mb4',
        }
    }
}
```

### 3. 数据库迁移

```bash
# 创建迁移文件
python manage.py makemigrations

# 应用迁移
python manage.py migrate
```

### 4. 启动服务器

```bash
python manage.py runserver
```

服务器将在 `http://localhost:8000` 启动。

## API接口

### 基础URL
- 会话接口: `http://localhost:8000/api/chat/conversation-sessions/`
- 消息接口: `http://localhost:8000/api/chat/conversation-messages/`
- 附件接口: `http://localhost:8000/api/chat/conversation-attachments/`

### 主要功能

#### 会话管理
```bash
# 创建会话
POST /api/chat/conversation-sessions/
{
    "user_id": "user123",
    "user_name": "张三",
    "model_name": "gpt-3.5-turbo",
    "created_by": "admin"
}

# 查询会话列表
GET /api/chat/conversation-sessions/?user_id=user123&ordering=-created_at

# 获取会话详情
GET /api/chat/conversation-sessions/{id}/

# 更新会话
PATCH /api/chat/conversation-sessions/{id}/

# 删除会话（软删除）
DELETE /api/chat/conversation-sessions/{id}/
```

#### 消息管理
```bash
# 创建消息
POST /api/chat/conversation-messages/
{
    "conversation_id": 1,
    "role": "user",
    "content": "你好，请帮我写一个Python函数",
    "token_count": 15,
    "created_by": "admin"
}

# 查询消息列表
GET /api/chat/conversation-messages/?conversation_id=1&role=user&ordering=created_at
```

#### 附件管理
```bash
# 创建附件记录
POST /api/chat/conversation-attachments/
{
    "conversation_id": 1,
    "file_name": "document.pdf",
    "file_type": "pdf",
    "file_url": "https://example.com/files/document.pdf",
    "parsed_content": "文件解析内容",
    "created_by": "admin"
}

# 查询附件列表
GET /api/chat/conversation-attachments/?conversation_id=1&file_type=pdf
```

## 过滤和排序

### 支持的过滤条件
- `user_id`: 用户ID（支持模糊查询）
- `user_name`: 用户名称（支持模糊查询）
- `model_name`: 模型名称（支持模糊查询）
- `conversation_id`: 会话ID
- `role`: 消息角色
- `file_name`: 文件名（支持模糊查询）
- `file_type`: 文件类型（支持模糊查询）
- `is_del`: 是否删除（0-否，1-是）
- `created_at__gte/lte`: 创建时间范围
- `updated_at__gte/lte`: 更新时间范围

### 支持的排序字段
- `created_at`: 创建时间
- `updated_at`: 更新时间
- `user_id`: 用户ID
- `user_name`: 用户名称
- `conversation_id`: 会话ID
- `role`: 角色
- `file_name`: 文件名

使用 `-` 前缀表示倒序，如：`-created_at`

## 测试

运行测试脚本验证API功能：

```bash
python test_api.py
```

## 项目结构

```
htestai/
├── apps/
│   ├── models/
│   │   └── models.py          # 数据模型
│   ├── serializers/
│   │   └── serializers.py     # 序列化器
│   ├── views/
│   │   └── views.py           # 视图
│   └── urls.py                # URL配置
├── htestai/
│   ├── settings.py            # 项目设置
│   └── urls.py                # 主URL配置
├── requirements.txt            # 依赖包
├── API_DOCUMENTATION.md       # API文档
├── test_api.py                # 测试脚本
└── README.md                  # 项目说明
```

## 依赖包

主要依赖包：
- Django 5.2.4
- Django REST Framework 3.16.0
- django-filter 25.1
- django-cors-headers 4.7.0
- mysqlclient 2.2.7

完整依赖列表请查看 `requirements.txt`。

## 开发说明

### 添加新功能
1. 在 `apps/models/models.py` 中定义数据模型
2. 在 `apps/serializers/serializers.py` 中创建序列化器
3. 在 `apps/views/views.py` 中实现视图
4. 在 `apps/urls.py` 中配置URL路由

### 数据库迁移
```bash
# 创建迁移文件
python manage.py makemigrations

# 应用迁移
python manage.py migrate

# 如果表已存在，使用fake标记
python manage.py migrate --fake-initial
```

## 许可证

MIT License

## 贡献

欢迎提交Issue和Pull Request！