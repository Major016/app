import os

BASE_DIR = os.path.dirname(os.path.dirname(os.path.abspath(os.path.join(__file__, os.pardir))))

LOG_DIR = os.path.join(BASE_DIR, 'logs')
# 确保日志目录存在（容器或首次启动时可能不存在）
try:
    os.makedirs(LOG_DIR, exist_ok=True)
except Exception:
    # 目录创建失败时不阻断启动，后续 FileHandler 仍可能报错，交由外层处理
    pass

TEMPLATES_DIR = os.path.join(BASE_DIR, 'templates')

SECRET_KEY = 'django-insecure-%5vt*(_p=e!m_ri#h00$w6sbiivpys(@zzqb5d1j91xut5x6%^'

# SECURITY WARNING: don't run with debug turned on in production!

ALLOWED_HOSTS = ['*']

# Application definition

INSTALLED_APPS = [
    'django.contrib.admin',
    'django.contrib.auth',
    'django.contrib.contenttypes',
    'django.contrib.sessions',
    'django.contrib.messages',
    'django.contrib.staticfiles',
    'corsheaders',
    'rest_framework',
    'django_filters',
    'apps'
]

MIDDLEWARE = [
    'corsheaders.middleware.CorsMiddleware',  # 放在最前面
    'django.middleware.security.SecurityMiddleware',
    'django.contrib.sessions.middleware.SessionMiddleware',
    'django.middleware.common.CommonMiddleware',
    'django.contrib.auth.middleware.AuthenticationMiddleware',
    'django.contrib.messages.middleware.MessageMiddleware',
    'django.middleware.clickjacking.XFrameOptionsMiddleware',
]

ROOT_URLCONF = 'htestai.urls'

TEMPLATES = [
    {
        'BACKEND': 'django.template.backends.django.DjangoTemplates',
        'DIRS': [TEMPLATES_DIR],
        'APP_DIRS': True,
        'OPTIONS': {
            'context_processors': [
                'django.template.context_processors.request',
                'django.contrib.auth.context_processors.auth',
                'django.contrib.messages.context_processors.messages',
            ],
        },
    },
]

WSGI_APPLICATION = 'htestai.wsgi.application'

LANGUAGE_CODE = 'zh-Hans'

TIME_ZONE = 'Asia/Shanghai'

USE_I18N = True

USE_L10N = True

USE_TZ = False

STATIC_URL = '/static/'

STATIC_ROOT = os.path.join(BASE_DIR, 'static/')

# 媒体文件配置
MEDIA_URL = '/uploads/'
MEDIA_ROOT = os.path.join(BASE_DIR, 'uploads/')

AUTH_PASSWORD_VALIDATORS = [
    {
        'NAME': 'django.contrib.auth.password_validation.UserAttributeSimilarityValidator',
    },
    {
        'NAME': 'django.contrib.auth.password_validation.MinimumLengthValidator',
    },
    {
        'NAME': 'django.contrib.auth.password_validation.CommonPasswordValidator',
    },
    {
        'NAME': 'django.contrib.auth.password_validation.NumericPasswordValidator',
    },
]

DEFAULT_AUTO_FIELD = 'django.db.models.BigAutoField'

# REST Framework 配置
REST_FRAMEWORK = {
    'DEFAULT_FILTER_BACKENDS': [
        'django_filters.rest_framework.DjangoFilterBackend',
        'rest_framework.filters.OrderingFilter',
    ],
    'DEFAULT_PAGINATION_CLASS': 'rest_framework.pagination.PageNumberPagination',
    'PAGE_SIZE': 10,
    'DEFAULT_PERMISSION_CLASSES': [
        'rest_framework.permissions.AllowAny',
    ],
}

CORS_ALLOW_CREDENTIALS = False

LOGGING = {
    'version': 1,  # 配置版本，固定为 1
    'disable_existing_loggers': False,  # 禁用默认日志器
    'formatters': {
        'verbose': {
            'format': '{levelname} {asctime} {module} {process:d} {thread:d} {message}',
            'style': '{',
        },
        'simple': {
            'format': '{levelname} {message}',
            'style': '{',
        },
        'detailed': {
            'format': '[{asctime}] {levelname} {name} {message}',
            'style': '{',
        },
        'json': {
            '()': 'utils.json_formatter.JSONFormatter',
        },
    },
    'handlers': {
        'console': {  # 控制台日志处理器
            'level': 'DEBUG',  # 日志级别设置为 DEBUG
            'class': 'logging.StreamHandler',  # 使用 StreamHandler 输出到控制台
            'formatter': 'simple',
        },
        'file': {  # 文件日志处理器
            'level': 'DEBUG',  # 日志级别设置为 DEBUG
            'class': 'logging.handlers.RotatingFileHandler',  # 使用滚动文件处理器
            'filename': os.path.join(LOG_DIR, 'django.log'),  # 日志文件名
            'formatter': 'detailed',
            'delay': True,
            'maxBytes': 50 * 1024 * 1024,  # 单个文件最大50MB
            'backupCount': 5,  # 保留5个备份文件
            'encoding': 'utf-8',
        },
        'error_file': {  # 错误日志文件处理器
            'level': 'ERROR',
            'class': 'logging.handlers.RotatingFileHandler',  # 使用滚动文件处理器
            'filename': os.path.join(LOG_DIR, 'error.log'),
            'formatter': 'detailed',
            'delay': True,
            'maxBytes': 50 * 1024 * 1024,  # 单个文件最大50MB
            'backupCount': 5,  # 保留5个备份文件
            'encoding': 'utf-8',
        },
        'apps_file': {  # 应用日志文件处理器
            'level': 'DEBUG',
            'class': 'logging.handlers.RotatingFileHandler',  # 使用滚动文件处理器
            'filename': os.path.join(LOG_DIR, 'apps.log'),
            'formatter': 'detailed',
            'delay': True,
            'maxBytes': 100 * 1024 * 1024,  # 单个文件最大100MB
            'backupCount': 10,  # 保留10个备份文件
            'encoding': 'utf-8',
        },
        'json_file': {  # JSON格式日志文件处理器
            'level': 'DEBUG',
            'class': 'logging.handlers.RotatingFileHandler',  # 使用滚动文件处理器
            'filename': os.path.join(LOG_DIR, 'sys-json.log'),
            'formatter': 'json',
            'delay': True,
            'maxBytes': 100 * 1024 * 1024,  # 单个文件最大100MB
            'backupCount': 10,  # 保留10个备份文件
            'encoding': 'utf-8',
        },
    },
    'loggers': {
        'django': {  # 默认的 Django 日志器
            'handlers': ['console', 'file', 'error_file'],
            'level': 'INFO',  # 生产环境建议设置为 INFO
            'propagate': True,  # 传播日志给父日志记录器
        },
        'django.request': {  # Django 请求日志器
            'handlers': ['console', 'file', 'error_file'],
            'level': 'DEBUG',
            'propagate': False,
        },
        'django.db.backends': {  # 数据库查询日志器
            'handlers': ['console'],
            'level': 'DEBUG',
            'propagate': False,
        },
        'apps': {  # 自定义的应用日志器
            'handlers': ['console', 'apps_file', 'error_file'],
            'level': 'DEBUG',  # 日志级别设置为 DEBUG
            'propagate': True,  # 传播日志给父日志记录器
        },
        'utils': {  # 工具模块日志器
            'handlers': ['console', 'apps_file', 'error_file'],
            'level': 'DEBUG',
            'propagate': True,
        },
    },
}


# Celery 配置
CELERY_ACCEPT_CONTENT = ['json']
CELERY_TASK_SERIALIZER = 'json'
CELERY_RESULT_SERIALIZER = 'json'
CELERY_TIMEZONE = TIME_ZONE
CELERY_TASK_TRACK_STARTED = True
CELERY_TASK_TIME_LIMIT = 30 * 60  # 任务超时时间 30 分钟
CELERY_BROKER_CONNECTION_RETRY_ON_STARTUP = True  # 启动时重试连接
CELERY_WORKER_CONCURRENCY = 2  # Worker 并发数，默认等于 CPU 核心数

# 队列配置
CELERY_TASK_DEFAULT_QUEUE = 'default'  # 默认队列

# 任务路由配置 - 将不同任务路由到不同队列
CELERY_TASK_ROUTES = {
    # 手动执行任务 -> 高优先级队列
    'apps.tasks.task_execution.manually_execute_single_task': {
        'queue': 'high_priority',
        'routing_key': 'high_priority',
    },
    # 普通执行任务 -> 普通优先级队列
    'apps.tasks.task_execution.execute_single_task': {
        'queue': 'normal_priority',
        'routing_key': 'normal_priority',
    },
}
