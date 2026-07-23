from pydantic import BaseModel

from .base import *

DEBUG = False

CORS_ALLOWED_ORIGINS = [
    "http://127.0.0.1:8000",
    "http://moka.dmz.dev.caijj.net",
    "http://htestai.apps01.ali-bj-dev03.shuheo.net",
]

# OSS 配置
ALI_OSS_CONFIG = {
    "endpoint": "http://oss-cn-beijing.aliyuncs.com",  # 替换成你的 endpoint
    "access_key_id": "xxxxxxxxxxxxxx",
    "access_key_secret": "xxxxxxxxxxxxxx",
    "bucket_name": "lattebank-htestconfig-dev",
}

DATABASES = {
    'default': {
        'ENGINE': 'django.db.backends.mysql',
        'NAME': 'htestai',  # 数据库名
        # 'USER': 'tomcat',  # 用户名
        # 'PASSWORD': '1qaz@WSX',  # 密码
        # 'HOST': 'devloan.db.ali-bj-dev01.shuheo.net',  # 数据库主机（或 IP）
        'HOST': 'localhost',  # 数据库主机（或 IP）
        'PORT': '3306',  # 默认端口
        'USER': 'root',  # 用户名
        'PASSWORD': '1qaz@WSX',  # 密码
        'OPTIONS': {
            'charset': 'utf8mb4',  # 支持 Emoji 等特殊字符
        }
    }
}

# 模型配置字典（本地）
LLM_MODEL_CONFIGS = {
    "base_url": "http://llmgateway.apps01.ali-bj-dev03.shuheo.net",
    "api_key": "sk-xxxxxxxxxxxxxx",
}

# WIKI配置
WIKI_CONFIG = {
    "host": "http://egressgw.ali-bj-dev01.shuheo.net/egress_wiki",
    "username": "codeassistant",
    "password": "xxxxxxxxxxxxxx"
}

HTESTAI_BASE_URL = "http://htestai.apps01.ali-bj-dev03.shuheo.net"

# 覆盖日志配置，使用JSON格式并保存到指定路径
LOGGING = {
    'version': 1,
    'disable_existing_loggers': False,
    'formatters': {
        'json': {
            '()': 'utils.json_formatter.JSONFormatter',
        },
    },
    'handlers': {
        'json_file': {
            'level': 'DEBUG',
            'class': 'logging.handlers.RotatingFileHandler',  # 使用滚动文件处理器
            'filename': '/usr/local/tomcat/logs/sys-json.log',
            'formatter': 'json',
            'delay': True,
            'maxBytes': 100 * 1024 * 1024,  # 单个文件最大100MB
            'backupCount': 10,  # 保留10个备份文件
            'encoding': 'utf-8',
        },
    },
    'root': {
        'handlers': ['json_file'],
        'level': 'INFO',
    },
    'loggers': {
        'django': {
            'handlers': ['json_file'],
            'level': 'INFO',
            'propagate': False,
        },
        'django.request': {
            'handlers': ['json_file'],
            'level': 'INFO',
            'propagate': False,
        },
        'apps': {
            'handlers': ['json_file'],
            'level': 'DEBUG',
            'propagate': False,
        },
        'utils': {
            'handlers': ['json_file'],
            'level': 'DEBUG',
            'propagate': False,
        },
    },
}

CELERY_BROKER_URL = os.environ.get('CELERY_BROKER_URL', 'redis://htestai.redis.ali-bj-sit01.shuheo.net:6379/0')
CELERY_RESULT_BACKEND = os.environ.get('CELERY_RESULT_BACKEND', 'redis://htestai.redis.ali-bj-sit01.shuheo.net:6379/0')

os.environ["VAULT_ADDR"] = "ali-bj-dev"

REQUIREMENT_ANALYSIS_WORKFLOW_ID = "e0dcb227aeaa4802b8202cb1ebb37b40"
