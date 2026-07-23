"""
IVR自动化测试平台 - FastAPI主应用
"""

from fastapi import FastAPI, HTTPException, Depends, status
from fastapi.middleware.cors import CORSMiddleware
from fastapi.security import HTTPBearer, HTTPAuthorizationCredentials
from contextlib import asynccontextmanager
import uvicorn
import logging
import os

from config.database import init_db, close_db
# from core.asr_manager import asr_manager
# from config.settings import settings
from routers import auth, users, test_cases, execution_sets, execution_history, oss_files, configs, caller_numbers, ivr_flows
from utils.auth import verify_token
from utils.logger import setup_logger

# 设置日志
setup_logger()
logger = logging.getLogger(__name__)

# 安全认证
security = HTTPBearer()

@asynccontextmanager
async def lifespan(app: FastAPI):
    """应用生命周期管理"""
    # 启动时初始化数据库连接
    logger.info("正在初始化数据库连接...")
    await init_db()
    logger.info("数据库连接初始化完成")

    # # 加载ASR模型
    # try:
    #     asr_manager.load_model(settings.IVR_CONFIG.get("ASR_MODEL", "medium"))
    #     logger.info("ASR模型加载成功")
    # except Exception as e:
    #     logger.error(f"ASR模型加载失败: {e}")

    # 启动执行引擎
    try:
        from services.execution_engine_v1 import execution_engine
        execution_engine.start()
        logger.info("执行引擎启动成功")
    except Exception as e:
        logger.error(f"执行引擎启动失败: {e}")

    yield

    # 关闭时清理资源
    try:
        from services.execution_engine_v1 import execution_engine
        execution_engine.stop()
        logger.info("执行引擎已停止")
    except Exception as e:
        logger.error(f"停止执行引擎失败: {e}")

    logger.info("正在关闭数据库连接...")
    await close_db()
    logger.info("数据库连接已关闭")

# 创建FastAPI应用
app = FastAPI(
    title="IVR自动化测试平台",
    description="专项自动化测试平台 - IVR测试系统",
    version="1.0.0",
    lifespan=lifespan
)

# 配置CORS
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # 开发环境允许所有来源
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 全局依赖：验证用户身份
async def get_current_user(credentials: HTTPAuthorizationCredentials = Depends(security)):
    """获取当前用户信息"""
    try:
        token = credentials.credentials
        user_info = verify_token(token)
        return user_info
    except Exception as e:
        logger.error(f"Token验证失败: {e}")
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="无效的认证令牌",
            headers={"WWW-Authenticate": "Bearer"},
        )

# 管理员权限依赖
async def get_admin_user(current_user: dict = Depends(get_current_user)):
    """验证管理员权限"""
    if current_user.get("role") != "管理员":
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="需要管理员权限"
        )
    return current_user

# 注册路由
app.include_router(auth.router, prefix="/api/auth", tags=["认证"])
app.include_router(
    users.router, 
    prefix="/api/users", 
    tags=["用户管理"],
    dependencies=[Depends(get_admin_user)]
)
app.include_router(
    test_cases.router,
    prefix="/api/v1/test-cases",
    tags=["用例设计"],
    dependencies=[Depends(get_current_user)]
)
app.include_router(
    execution_sets.router,
    prefix="/api/execution-sets",
    tags=["用例执行"],
    dependencies=[Depends(get_current_user)]
)
app.include_router(
    execution_history.router,
    prefix="/api",
    tags=["执行历史"],
    dependencies=[Depends(get_current_user)]
)
app.include_router(
    oss_files.router,
    tags=["OSS文件"],
    dependencies=[Depends(get_current_user)]
)
app.include_router(
    configs.router,
    prefix="/api",
    tags=["配置管理"],
    dependencies=[Depends(get_current_user)]
)
app.include_router(
    caller_numbers.router,
    prefix="/api",
    tags=["号码管理"],
    dependencies=[Depends(get_current_user)]
)
app.include_router(
    ivr_flows.router,
    prefix="/api/v1/ivr-flows",
    tags=["IVR流程"],
    dependencies=[Depends(get_current_user)]
)

@app.get("/")
async def root():
    """根路径"""
    return {"message": "IVR自动化测试平台 API"}

@app.get("/api/health")
async def health_check():
    """健康检查"""
    return {"status": "healthy", "message": "服务运行正常"}

@app.get("/api/user/info")
async def get_user_info(current_user: dict = Depends(get_current_user)):
    """获取当前用户信息"""
    return {
        "username": current_user.get("username"),
        "role": current_user.get("role"),
        "organization": current_user.get("organization")
    }

if __name__ == "__main__":
    # 获取环境变量决定是否启用热重载
    reload_mode = os.getenv("RELOAD_MODE", "false").lower() == "true"

    uvicorn.run(
        "main:app",
        host="0.0.0.0",
        port=8000,
        reload=reload_mode,  # 通过环境变量控制
        log_level="info"
    )
