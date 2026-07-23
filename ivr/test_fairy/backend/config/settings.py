"""
应用配置设置
"""

import os
from typing import Dict, Any
from dotenv import load_dotenv

# 加载 .env 文件
load_dotenv()

class Settings:
    """应用配置类"""

    # 数据库配置 - 从 .env 文件读取
    DB_HOST: str = os.getenv("DB_HOST", "localhost")
    DB_USER: str = os.getenv("DB_USER", "root")
    DB_PASSWORD: str = os.getenv("DB_PASSWORD", "123456")
    DB_PORT: str = os.getenv("DB_PORT", "3306")
    DB_NAME: str = os.getenv("DB_NAME", "test_fairy")

    # IVR流程图数据库配置 - 从 .env 文件读取
    IVR_DB_HOST: str = os.getenv("IVR_DB_HOST", "localhost")
    IVR_DB_USER: str = os.getenv("IVR_DB_USER", "root")
    IVR_DB_PASSWORD: str = os.getenv("IVR_DB_PASSWORD", "123456")
    IVR_DB_PORT: str = os.getenv("IVR_DB_PORT", "3306")
    IVR_DB_NAME: str = os.getenv("IVR_DB_NAME", "callcenterivr")
    IVR_OSS_BUCKET_NAME: str = os.getenv("IVR_OSS_BUCKET_NAME", "lattebank-callcenterivr-sit")
    IVR_OSS_BASE_PATH: str = os.getenv("IVR_OSS_BASE_PATH", "ivr_video")

    @property
    def database_url(self) -> str:
        """构建数据库连接URL"""
        return f"mysql+aiomysql://{self.DB_USER}:{self.DB_PASSWORD}@{self.DB_HOST}:{self.DB_PORT}/{self.DB_NAME}"

    @property
    def ivr_database_url(self) -> str:
        """构建IVR流程图数据库连接URL"""
        return f"mysql+pymysql://{self.IVR_DB_USER}:{self.IVR_DB_PASSWORD}@{self.IVR_DB_HOST}:{self.IVR_DB_PORT}/{self.IVR_DB_NAME}"
    
    # JWT配置 - 从 .env 文件读取
    SECRET_KEY: str = os.getenv("SECRET_KEY", "your-secret-key-here-change-in-production")
    ALGORITHM: str = os.getenv("ALGORITHM", "HS256")
    ACCESS_TOKEN_EXPIRE_MINUTES: int = int(os.getenv("ACCESS_TOKEN_EXPIRE_MINUTES", "30"))
    
    # 应用配置
    DEBUG: bool = True
    APP_NAME: str = "IVR自动化测试平台"
    VERSION: str = "1.0.0"
    
    # 日志配置
    LOG_LEVEL: str = os.getenv("LOG_LEVEL", "INFO")
    LOG_DIR: str = os.getenv("LOG_DIR", "./logs")

    @property
    def LOG_FILE(self) -> str:
        """日志文件路径"""
        return os.path.join(self.LOG_DIR, "app.log")

    # 录音保存目录
    RECORDINGS_DIR: str = os.getenv("RECORDINGS_DIR", "./recordings")


    # OSS配置 - 从 .env 文件读取
    OSS_BUCKET_NAME: str = os.getenv("OSS_BUCKET_NAME", "lattebank-htestauto-sit")
    OSS_BASE_PATH: str = os.getenv("OSS_BASE_PATH", "test_fairy")
    OSS_ENDPOINT: str = os.getenv("OSS_ENDPOINT", "http://oss-cn-beijing.aliyuncs.com")
    VAULT_URL: str = os.getenv("VAULT_URL", "http://vault.ali-bj-sit01.shuheo.net/")
    VAULT_ROLE_ID: str = os.getenv("VAULT_ROLE_ID", "testoss")
    VAULT_SECRET_ID: str = os.getenv("VAULT_SECRET_ID", "")

    # ASR配置
    APPKEY: str = os.getenv("APPKEY", "xxxxxxxxxxxx")
    ACCESS_KEY_ID: str = os.getenv("ACCESS_KEY_ID", "xxxxxxxxxxxx")
    ACCESS_KEY_SECRET: str = os.getenv("ACCESS_KEY_SECRET", "xxxxxxxxxxxx")

    # IVR执行引擎配置
    WORKER_COUNT: int = int(os.getenv("WORKER_COUNT", "1"))



    @property
    def IVR_CONFIG(self) -> Dict[str, Any]:
        """IVR配置字典"""
        return {
            "WORKER_COUNT": self.WORKER_COUNT,
            "OSS_BUCKET_NAME": self.OSS_BUCKET_NAME,  # 修正拼写错误
            "OSS_BASE_PATH": self.OSS_BASE_PATH,
            "RECORDINGS_DIR": self.RECORDINGS_DIR,
            "LOG_DIR": self.LOG_DIR,
        }

    # 兼容性属性
    VAULT_ROLE: str = VAULT_ROLE_ID

    @property
    def OSS_CONFIG(self) -> Dict[str, Any]:
        """OSS配置字典"""
        return {
            "BUCKET_NAME": self.OSS_BUCKET_NAME,
            "ENDPOINT": self.OSS_ENDPOINT,
            "VAULT_URL": self.VAULT_URL,
            "VAULT_ROLE": self.VAULT_ROLE_ID,
            "VAULT_SECRET_ID": self.VAULT_SECRET_ID,
            "BASE_PATH": self.OSS_BASE_PATH
        }
    
    # 执行引擎配置
    EXECUTION_CONFIG: Dict[str, Any] = {
        "WORKER_COUNT": 1,
        "QUEUE_SIZE": 100,
        "TIMEOUT_SECONDS": 600,  # 10分钟
        "RETRY_COUNT": 3
    }
    
    def __init__(self):
        """初始化配置"""
        # 从环境变量读取调试模式
        self.DEBUG = os.getenv("DEBUG", "true").lower() == "true"

# 创建全局配置实例
settings = Settings()
