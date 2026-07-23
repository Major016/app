"""
数据库配置和连接管理
"""

from sqlalchemy.ext.asyncio import create_async_engine, AsyncSession, async_sessionmaker
from sqlalchemy.orm import declarative_base, sessionmaker
from sqlalchemy import MetaData, text, create_engine
import logging

logger = logging.getLogger(__name__)

# 导入配置
from .settings import settings

# 数据库配置
DATABASE_URL = settings.database_url

# 创建异步数据库引擎
engine = create_async_engine(
    DATABASE_URL,
    echo=settings.DEBUG,  # 根据DEBUG设置决定是否输出SQL日志
    pool_pre_ping=True,
    pool_recycle=3600,
    pool_size=5,
    max_overflow=10
)

# 创建异步会话工厂
AsyncSessionLocal = async_sessionmaker(
    engine,
    class_=AsyncSession,
    expire_on_commit=False
)

# 创建同步数据库引擎（用于执行引擎）
sync_database_url = DATABASE_URL.replace("aiomysql", "pymysql")
sync_engine = create_engine(
    sync_database_url,
    echo=settings.DEBUG,  # 根据DEBUG设置决定是否输出SQL日志
    pool_pre_ping=True,
    pool_recycle=3600,
    pool_size=5,
    max_overflow=10
)

# 创建同步会话工厂
SyncSessionLocal = sessionmaker(
    sync_engine,
    expire_on_commit=False
)

# 创建基础模型类
Base = declarative_base()

# 元数据
metadata = MetaData()

async def get_db():
    """获取异步数据库会话"""
    async with AsyncSessionLocal() as session:
        try:
            yield session
        finally:
            await session.close()

def get_sync_db():
    """获取同步数据库会话"""
    session = SyncSessionLocal()
    try:
        yield session
    finally:
        session.close()

async def init_db():
    """初始化数据库连接"""
    try:
        # 测试异步连接
        async with engine.begin() as conn:
            await conn.execute(text("SELECT 1"))
        
        logger.info("数据库连接成功")
        
    except Exception as e:
        logger.error(f"数据库连接失败: {e}")
        raise

async def close_db():
    """关闭数据库连接"""
    try:
        await engine.dispose()
        sync_engine.dispose()
        logger.info("数据库连接已关闭")
    except Exception as e:
        logger.error(f"关闭数据库连接失败: {e}")

# 测试数据库连接
async def test_connection():
    """测试数据库连接"""
    try:
        async with AsyncSessionLocal() as session:
            result = await session.execute(text("SELECT 1 as test"))
            row = result.fetchone()
            return row[0] == 1
    except Exception as e:
        logger.error(f"数据库连接测试失败: {e}")
        return False
