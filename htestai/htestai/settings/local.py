from .base import *

DEBUG = True

CORS_ALLOWED_ORIGINS = ["http://127.0.0.1:8000"]

# OSS 配置
ALI_OSS_CONFIG = {
    "endpoint": "http://oss-cn-beijing.aliyuncs.com",  # 替换成你的 endpoint
    "access_key_id": "xxxxxxxxxxxxx",
    "access_key_secret": "xxxxxxxxxxxxx",
    "bucket_name": "lattebank-htestconfig-sit",
}

DATABASES = {
    'default': {
        'ENGINE': 'django.db.backends.mysql',
        'NAME': 'htestai',  # 数据库名
        'USER': 'sit_user_468506f',  # 用户名
        'PASSWORD': 'sit_user_468506f_f8f455',  # 密码
        'HOST': 'cjjcommon.db.ali-bj-sit01.shuheo.net',  # 数据库主机（或 IP）
        'PORT': '3306',  # 默认端口
        'OPTIONS': {
            'charset': 'utf8mb4',  # 支持 Emoji 等特殊字符
        }
    }
}

# 模型配置字典（本地）
LLM_MODEL_CONFIGS = {
    "base_url": "http://llmgateway.apps01.ali-bj-sit03.shuheo.net",
    "api_key": "sk-xxxxxxxxxxxxx",
}

os.environ["LANGCHAIN_TRACING_V2"] = "true"
os.environ["LANGCHAIN_API_KEY"] = "xxxxxxxxxxxxxxx"
os.environ["LANGCHAIN_PROJECT"] = "htestai"

# WIKI配置
WIKI_CONFIG = {
    "host": "http://egressgw.ali-bj-dev01.shuheo.net/egress_wiki",
    "username": "codeassistant",
    "password": "xxxxxxxxxxxxx"
}

HTESTAI_BASE_URL = "http://localhost:8100"

# 覆盖日志配置，使用JSON格式并保存到当前logs目录

LOGGING = {
    'version': 1,
    'disable_existing_loggers': False,
    'formatters': {
        'json': {
            '()': 'utils.json_formatter.JSONFormatter',
        },
        'simple': {
            'format': '[%(levelname)s][%(asctime)s][%(filename)s:%(lineno)d]%(message)s'
        },
    },
    'handlers': {
        'console': {  # 控制台日志处理器
            'level': 'DEBUG',
            'class': 'logging.StreamHandler',  # 使用 StreamHandler 输出到控制台
            'formatter': 'simple',
        },
        'json_file': {
            'level': 'DEBUG',
            'class': 'logging.handlers.RotatingFileHandler',  # 使用滚动文件处理器
            'filename': os.path.join(LOG_DIR, 'sys-json.log'),  # 使用配置的路径
            'formatter': 'json',
            'delay': False,  # 改为False，立即创建文件
            'maxBytes': 100 * 1024 * 1024,  # 单个文件最大100MB
            'backupCount': 10,  # 保留10个备份文件
            'encoding': 'utf-8',
        },
    },
    'root': {
        'handlers':  ['json_file'],
        'level': 'INFO',
        'propagate': False,  # 防止重复输出
    },
    'loggers': {
        'django': {
            'handlers': ['console', 'json_file'],
            'level': 'INFO',
            'propagate': False,  # 不传播到root，避免重复
        },
        'django.request': {
            'handlers': ['console', 'json_file'],
            'level': 'INFO',
            'propagate': False,
        },
        'apps': {
            'handlers': ['console', 'json_file'],
            'level': 'DEBUG',
            'propagate': False,  # 不传播到root，避免重复
        },
        'utils': {
            'handlers': ['console', 'json_file'],
            'level': 'DEBUG',
            'propagate': False,  # 不传播到root，避免重复
        },
        # 添加所有实际使用的logger，确保它们都能输出到文件
        'task_execution_core': {
            'handlers': ['console', 'json_file'],
            'level': 'DEBUG',
            'propagate': False,
        },
        # Celery 任务日志配置
        'celery_tasks': {
            'handlers': ['console', 'json_file'],
            'level': 'DEBUG',
            'propagate': False,
        },
        # Celery 框架自身日志配置
        'celery': {
            'handlers': ['console', 'json_file'],
            'level': 'INFO',
            'propagate': False,
        },
        'celery.task': {
            'handlers': ['console', 'json_file'],
            'level': 'INFO',
            'propagate': False,
        },
    },
}

CELERY_BROKER_URL = os.environ.get('CELERY_BROKER_URL', 'redis://htestai.redis.ali-bj-sit01.shuheo.net:6379/0')
CELERY_RESULT_BACKEND = os.environ.get('CELERY_RESULT_BACKEND', 'redis://htestai.redis.ali-bj-sit01.shuheo.net:6379/0')

os.environ["VAULT_ADDR"] = "ali-bj-sit"

REQUIREMENT_ANALYSIS_WORKFLOW_ID = "e0dcb227aeaa4802b8202cb1ebb37b40"
