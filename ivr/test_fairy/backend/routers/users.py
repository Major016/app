"""
用户管理路由
"""

from fastapi import APIRouter, Depends, HTTPException, status, Query
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select, func, and_, or_
from pydantic import BaseModel, validator
from typing import Optional, List
import re

from config.database import get_db
from models.user import User, UserStatus, UserRole
from utils.auth import get_password_hash

router = APIRouter()

class UserQuery(BaseModel):
    """用户查询参数"""
    username: Optional[str] = None
    organization: Optional[str] = None
    status: Optional[str] = None
    role: Optional[str] = None
    page: int = 1
    page_size: int = 20

class UserCreate(BaseModel):
    """创建用户请求"""
    username: str
    organization: str
    status: str = "在职"
    role: str = "普通用户"
    
    @validator('username')
    def validate_username(cls, v):
        if not re.match(r'^[a-zA-Z0-9_]+$', v):
            raise ValueError('用户名只能包含字母、数字和下划线')
        if len(v) > 60:
            raise ValueError('用户名长度不能超过60个字符')
        return v
    
    @validator('organization')
    def validate_organization(cls, v):
        if len(v) > 200:
            raise ValueError('组织机构长度不能超过200个字符')
        return v

class UserUpdate(BaseModel):
    """更新用户请求"""
    organization: str
    status: str
    role: str
    
    @validator('organization')
    def validate_organization(cls, v):
        if len(v) > 200:
            raise ValueError('组织机构长度不能超过200个字符')
        return v

class UserResponse(BaseModel):
    """用户响应"""
    id: int
    username: str
    organization: str
    status: str
    role: str
    created_at: str
    updated_at: str

class UserListResponse(BaseModel):
    """用户列表响应"""
    items: List[UserResponse]
    total: int
    page: int
    page_size: int

@router.get("/", response_model=UserListResponse)
async def get_users(
    username: Optional[str] = Query(None, description="用户名模糊查询"),
    organization: Optional[str] = Query(None, description="组织机构模糊查询"),
    status: Optional[str] = Query(None, description="状态"),
    role: Optional[str] = Query(None, description="角色"),
    page: int = Query(1, ge=1, description="页码"),
    page_size: int = Query(20, ge=1, le=100, description="每页大小"),
    db: AsyncSession = Depends(get_db)
):
    """查询用户列表"""
    # 构建查询条件
    conditions = []
    if username:
        conditions.append(User.username.like(f"%{username}%"))
    if organization:
        conditions.append(User.organization.like(f"%{organization}%"))
    if status:
        status_value = UserStatus.ACTIVE if status == "在职" else UserStatus.INACTIVE
        conditions.append(User.status == status_value)
    if role:
        role_value = UserRole.ADMIN if role == "管理员" else UserRole.USER
        conditions.append(User.role == role_value)
    
    # 查询总数
    count_stmt = select(func.count(User.id))
    if conditions:
        count_stmt = count_stmt.where(and_(*conditions))
    
    count_result = await db.execute(count_stmt)
    total = count_result.scalar()
    
    # 查询数据
    stmt = select(User).order_by(User.updated_at.desc())
    if conditions:
        stmt = stmt.where(and_(*conditions))
    
    stmt = stmt.offset((page - 1) * page_size).limit(page_size)
    result = await db.execute(stmt)
    users = result.scalars().all()
    
    return UserListResponse(
        items=[
            UserResponse(
                id=user.id,
                username=user.username,
                organization=user.organization,
                status=UserStatus.get_name(user.status),
                role=UserRole.get_name(user.role),
                created_at=user.created_at.isoformat(),
                updated_at=user.updated_at.isoformat()
            ) for user in users
        ],
        total=total,
        page=page,
        page_size=page_size
    )

@router.post("/", response_model=dict)
async def create_user(
    user_data: UserCreate,
    current_user: dict = Depends(lambda: {"sub": "admin"}),  # 临时处理
    db: AsyncSession = Depends(get_db)
):
    """创建用户"""
    # 检查用户名是否已存在
    stmt = select(User).where(User.username == user_data.username)
    result = await db.execute(stmt)
    existing_user = result.scalar_one_or_none()
    
    if existing_user:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="用户名已存在"
        )
    
    # 转换状态和角色
    status_value = UserStatus.ACTIVE if user_data.status == "在职" else UserStatus.INACTIVE
    role_value = UserRole.ADMIN if user_data.role == "管理员" else UserRole.USER

    # 创建用户
    new_user = User(
        username=user_data.username,
        password=get_password_hash("123@qaz"),  # 初始密码
        organization=user_data.organization,
        status=status_value,
        role=role_value,
        created_by=current_user["sub"],
        updated_by=current_user["sub"]
    )
    
    db.add(new_user)
    await db.commit()
    await db.refresh(new_user)
    
    return {
        "message": "用户创建成功",
        "initial_password": "123@qaz",
        "user_id": new_user.id
    }

@router.put("/{user_id}", response_model=dict)
async def update_user(
    user_id: int,
    user_data: UserUpdate,
    current_user: dict = Depends(lambda: {"sub": "admin"}),  # 临时处理
    db: AsyncSession = Depends(get_db)
):
    """更新用户"""
    # 查询用户
    stmt = select(User).where(User.id == user_id)
    result = await db.execute(stmt)
    user = result.scalar_one_or_none()
    
    if not user:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="用户不存在"
        )
    
    # 转换状态和角色
    status_value = UserStatus.ACTIVE if user_data.status == "在职" else UserStatus.INACTIVE
    role_value = UserRole.ADMIN if user_data.role == "管理员" else UserRole.USER

    # 更新用户信息
    user.organization = user_data.organization
    user.status = status_value
    user.role = role_value
    user.updated_by = current_user["sub"]
    
    await db.commit()
    
    return {"message": "用户更新成功"}

@router.post("/{user_id}/reset-password", response_model=dict)
async def reset_password(
    user_id: int,
    current_user: dict = Depends(lambda: {"sub": "admin"}),  # 临时处理
    db: AsyncSession = Depends(get_db)
):
    """重置用户密码"""
    # 查询用户
    stmt = select(User).where(User.id == user_id)
    result = await db.execute(stmt)
    user = result.scalar_one_or_none()
    
    if not user:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="用户不存在"
        )
    
    # 重置密码
    user.password = get_password_hash("123@qaz")
    user.updated_by = current_user["sub"]
    
    await db.commit()
    
    return {
        "message": "密码重置成功",
        "new_password": "123@qaz"
    }
