"""
认证路由
"""

from fastapi import APIRouter, Depends, HTTPException, status
from fastapi.security import HTTPBearer
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select
from pydantic import BaseModel, validator
from datetime import timedelta
import re
from config.settings import settings
from config.database import get_db
from models.user import User
from utils.auth import verify_password, create_access_token, get_password_hash, validate_password_complexity, get_current_user

router = APIRouter()
security = HTTPBearer()

class LoginRequest(BaseModel):
    """登录请求"""
    username: str
    password: str
    remember_me: bool = False

class LoginResponse(BaseModel):
    """登录响应"""
    access_token: str
    token_type: str
    user_info: dict

class ChangePasswordRequest(BaseModel):
    """修改密码请求"""
    old_password: str
    new_password: str
    confirm_password: str

    @validator('new_password')
    def validate_new_password(cls, v):
        """验证新密码复杂度"""
        if len(v) < 8:
            raise ValueError('密码长度至少8位')

        # 检查密码复杂度：至少包含大小写字母、数字、特殊字符中的三类
        categories = 0
        if re.search(r'[a-z]', v):  # 小写字母
            categories += 1
        if re.search(r'[A-Z]', v):  # 大写字母
            categories += 1
        if re.search(r'[0-9]', v):  # 数字
            categories += 1
        if re.search(r'[!@#$%^&*(),.?":{}|<>]', v):  # 特殊字符
            categories += 1

        if categories < 3:
            raise ValueError('密码必须包含大小写字母、数字和特殊字符中的至少三类')

        return v

    @validator('confirm_password')
    def validate_confirm_password(cls, v, values):
        """验证确认密码"""
        if 'new_password' in values and v != values['new_password']:
            raise ValueError('新密码和确认密码不一致')
        return v

class ChangePasswordRequest(BaseModel):
    """修改密码请求"""
    old_password: str
    new_password: str
    confirm_password: str

@router.post("/login", response_model=LoginResponse)
async def login(request: LoginRequest, db: AsyncSession = Depends(get_db)):
    """用户登录"""
    # 查询用户
    stmt = select(User).where(User.username == request.username)
    result = await db.execute(stmt)
    user = result.scalar_one_or_none()
    
    if not user or not verify_password(request.password, user.password):
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="用户名或密码错误"
        )
    
    # 检查用户状态（现在status是数字：0=离职，1=在职）
    from models.user import UserStatus
    if user.status == UserStatus.INACTIVE:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="账户已被禁用"
        )
    
    # 创建访问令牌
    from models.user import UserRole
    # access_token_expires = timedelta(days=30) if request.remember_me else timedelta(minutes=30)
    access_token_expires = timedelta(minutes=settings.ACCESS_TOKEN_EXPIRE_MINUTES) if request.remember_me else timedelta(minutes=30)
    access_token = create_access_token(
        data={
            "sub": user.username,
            "user_id": user.id,
            "role": UserRole.get_name(user.role),
            "organization": user.organization
        },
        expires_delta=access_token_expires
    )

    return LoginResponse(
        access_token=access_token,
        token_type="bearer",
        user_info={
            "username": user.username,
            "role": UserRole.get_name(user.role),
            "organization": user.organization
        }
    )

@router.post("/change-password")
async def change_password(
    request: ChangePasswordRequest,
    current_user: dict = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """修改密码"""
    # 验证新密码一致性
    if request.new_password != request.confirm_password:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="新密码和确认密码不一致"
        )
    
    # 查询用户
    stmt = select(User).where(User.username == current_user["sub"])
    result = await db.execute(stmt)
    user = result.scalar_one_or_none()
    
    if not user:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="用户不存在"
        )
    
    # 验证原密码
    if not verify_password(request.old_password, user.password):
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="原密码错误"
        )
    
    # 验证新旧密码不同
    if request.old_password == request.new_password:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="新密码不能与原密码相同"
        )
    
    # 验证密码复杂度
    if not validate_password_complexity(request.new_password):
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="密码必须至少8位，且包含大小写字母、数字和特殊字符中的至少三类"
        )
    
    # 更新密码
    user.password = get_password_hash(request.new_password)
    user.updated_by = user.username
    
    await db.commit()
    
    return {"message": "密码修改成功，请重新登录"}

@router.post("/logout")
async def logout():
    """用户登出"""
    # 由于使用JWT，服务端无状态，客户端删除token即可
    return {"message": "登出成功"}

@router.get("/user/info")
async def get_user_info(current_user: dict = Depends(lambda: None)):
    """获取当前用户信息"""
    # 这里需要实现获取当前用户的逻辑
    # 临时返回固定数据
    return {
        "username": "admin",
        "role": "管理员",
        "organization": "系统管理"
    }
