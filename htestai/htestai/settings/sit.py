from .base import *

DEBUG = False

CORS_ALL_ALLOWED_ORIGINS = True

CORS_ALLOWED_ORIGINS = [
    "http://127.0.0.1:8000",
    "http://127.0.0.1:7890",
    "http://moka.dmz.sit.caijj.net",
    "http://htestai.apps01.ali-bj-sit03.shuheo.net",
    "http://htestai.apps.ali-bj-prd01.shuheo.net",
]

# OSS 配置
ALI_OSS_CONFIG = {
    "endpoint": "http://oss-cn-beijing-internal.aliyuncs.com",  # 替换成你的 endpoint
    "access_key_id": "xxxxxxxxxxxxxx",
    "access_key_secret": "xxxxxxxxxxxxxx",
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
    "api_key": "sk-xxxxxxxxxxxxxx",
}

# WIKI配置
WIKI_CONFIG = {
    "host": "http://egressgw.ali-bj-sit01.shuheo.net/egress_wiki_prod",
    "username": "codeassistant",
    "password": "xxxxxxxxxxxxxx"
}

HTESTAI_BASE_URL = "http://htestai.apps01.ali-bj-sit03.shuheo.net"

# 覆盖日志配置，使用JSON格式并保存到指定路径
LOG_FILE_PATH = '/usr/local/tomcat/logs/sys-json.log'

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
            'filename': LOG_FILE_PATH,  # 使用配置的路径
            'formatter': 'json',
            'delay': False,  # 改为False，立即创建文件
            'maxBytes': 100 * 1024 * 1024,  # 单个文件最大100MB
            'backupCount': 10,  # 保留10个备份文件
            'encoding': 'utf-8',
        },
    },
    'root': {
        'handlers': ['json_file'],
        'level': 'INFO',
        'propagate': False,  # 防止重复输出
    },
    'loggers': {
        'django': {
            'handlers': ['json_file'],
            'level': 'INFO',
            'propagate': False,  # 不传播到root，避免重复
        },
        'django.request': {
            'handlers': ['json_file'],
            'level': 'INFO',
            'propagate': False,
        },
        'apps': {
            'handlers': ['json_file'],
            'level': 'DEBUG',
            'propagate': False,  # 不传播到root，避免重复
        },
        'utils': {
            'handlers': ['json_file'],
            'level': 'DEBUG',
            'propagate': False,  # 不传播到root，避免重复
        },
        # 添加所有实际使用的logger，确保它们都能输出到文件
        'task_execution_core': {
            'handlers': ['json_file'],
            'level': 'DEBUG',
            'propagate': False,
        },
        # Celery 任务日志配置
        'celery_tasks': {
            'handlers': ['json_file'],
            'level': 'DEBUG',
            'propagate': False,
        },
        # Celery 框架自身日志配置
        'celery': {
            'handlers': ['json_file'],
            'level': 'INFO',
            'propagate': False,
        },
        'celery.task': {
            'handlers': ['json_file'],
            'level': 'INFO',
            'propagate': False,
        },
    },
}

CELERY_BROKER_URL = os.environ.get('CELERY_BROKER_URL', 'redis://htestai.redis.ali-bj-sit01.shuheo.net:6379/0')
CELERY_RESULT_BACKEND = os.environ.get('CELERY_RESULT_BACKEND', 'redis://htestai.redis.ali-bj-sit01.shuheo.net:6379/0')


os.environ["VAULT_ADDR"] = "ali-bj-sit"

REQUIREMENT_ANALYSIS_WORKFLOW_ID = "e0dcb227aeaa4802b8202cb1ebb37b40"