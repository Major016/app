"""
主叫号码管理路由
"""

from fastapi import APIRouter, Depends, HTTPException, status, Query
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select, and_, or_, func
from pydantic import BaseModel, validator
from typing import Optional, List
import logging

from config.database import get_db
from models.caller_number import CallerNumber, CallerNumberStatus
from utils.auth import get_current_user

router = APIRouter()
logger = logging.getLogger(__name__)

class CallerNumberResponse(BaseModel):
    """主叫号码响应"""
    id: int
    number: str
    passwd: str
    domain: str
    proxy: Optional[str]
    remark: Optional[str]
    status: str
    status_value: int
    created_by: str
    updated_by: str
    created_at: str
    updated_at: str

class CallerNumberListResponse(BaseModel):
    """主叫号码列表响应"""
    items: List[CallerNumberResponse]
    total: int
    page: int
    page_size: int

class CallerNumberCreate(BaseModel):
    """创建主叫号码请求"""
    number: str
    passwd: str
    domain: str
    proxy: Optional[str] = None
    remark: Optional[str] = None
    status: int = CallerNumberStatus.ENABLED

    @validator('number')
    def validate_number(cls, v):
        if not v or not v.strip():
            raise ValueError('号码不能为空')
        if len(v.strip()) > 20:
            raise ValueError('号码长度不能超过20位')
        return v.strip()

    @validator('passwd')
    def validate_passwd(cls, v):
        if not v or not v.strip():
            raise ValueError('密码不能为空')
        return v.strip()

    @validator('domain')
    def validate_domain(cls, v):
        if not v or not v.strip():
            raise ValueError('SIP域不能为空')
        if len(v.strip()) > 255:
            raise ValueError('SIP域长度不能超过255位')
        return v.strip()

    @validator('proxy')
    def validate_proxy(cls, v):
        if v and len(v.strip()) > 255:
            raise ValueError('SIP代理长度不能超过255位')
        return v.strip() if v else None

    @validator('remark')
    def validate_remark(cls, v):
        if v and len(v.strip()) > 255:
            raise ValueError('描述长度不能超过255位')
        return v.strip() if v else None

    @validator('status')
    def validate_status(cls, v):
        if v not in [CallerNumberStatus.DISABLED, CallerNumberStatus.ENABLED]:
            raise ValueError('状态值无效')
        return v

class CallerNumberUpdate(BaseModel):
    """更新主叫号码请求"""
    number: str
    passwd: Optional[str] = None
    domain: str
    proxy: Optional[str] = None
    remark: Optional[str] = None
    status: int

    @validator('number')
    def validate_number(cls, v):
        if not v or not v.strip():
            raise ValueError('号码不能为空')
        if len(v.strip()) > 20:
            raise ValueError('号码长度不能超过20位')
        return v.strip()

    @validator('passwd')
    def validate_passwd(cls, v):
        if v and not v.strip():
            raise ValueError('密码不能为空字符串')
        return v.strip() if v else None

    @validator('domain')
    def validate_domain(cls, v):
        if not v or not v.strip():
            raise ValueError('SIP域不能为空')
        if len(v.strip()) > 255:
            raise ValueError('SIP域长度不能超过255位')
        return v.strip()

    @validator('proxy')
    def validate_proxy(cls, v):
        if v and len(v.strip()) > 255:
            raise ValueError('SIP代理长度不能超过255位')
        return v.strip() if v else None

    @validator('remark')
    def validate_remark(cls, v):
        if v and len(v.strip()) > 255:
            raise ValueError('描述长度不能超过255位')
        return v.strip() if v else None

    @validator('status')
    def validate_status(cls, v):
        if v not in [CallerNumberStatus.DISABLED, CallerNumberStatus.ENABLED]:
            raise ValueError('状态值无效')
        return v

class CallerNumberQuery(BaseModel):
    """主叫号码查询请求"""
    number: Optional[str] = None
    domain: Optional[str] = None
    proxy: Optional[str] = None
    status: Optional[int] = None
    page: int = 1
    page_size: int = 10

@router.get("/caller-numbers", response_model=CallerNumberListResponse)
async def get_caller_numbers(
    number: Optional[str] = Query(None, description="号码"),
    domain: Optional[str] = Query(None, description="SIP域"),
    proxy: Optional[str] = Query(None, description="SIP代理"),
    status: Optional[int] = Query(None, description="状态"),
    page: int = Query(1, ge=1, description="页码"),
    page_size: int = Query(10, ge=1, le=100, description="每页数量"),
    db: AsyncSession = Depends(get_db)
):
    """获取主叫号码列表"""
    try:
        # 构建查询条件
        conditions = []
        if number:
            conditions.append(CallerNumber.number.like(f"%{number}%"))
        if domain:
            conditions.append(CallerNumber.domain.like(f"%{domain}%"))
        if proxy:
            conditions.append(CallerNumber.proxy.like(f"%{proxy}%"))
        if status is not None:
            conditions.append(CallerNumber.status == status)

        # 构建查询
        query = select(CallerNumber)
        if conditions:
            query = query.where(and_(*conditions))

        # 获取总数
        count_query = select(func.count(CallerNumber.id))
        if conditions:
            count_query = count_query.where(and_(*conditions))
        
        total_result = await db.execute(count_query)
        total = total_result.scalar()

        # 分页查询
        query = query.order_by(CallerNumber.created_at.desc())
        query = query.offset((page - 1) * page_size).limit(page_size)
        
        result = await db.execute(query)
        caller_numbers = result.scalars().all()

        return CallerNumberListResponse(
            items=[
                CallerNumberResponse(
                    id=caller_number.id,
                    number=caller_number.number,
                    passwd=caller_number.passwd,
                    domain=caller_number.domain,
                    proxy=caller_number.proxy,
                    remark=caller_number.remark,
                    status=CallerNumberStatus.get_name(caller_number.status),
                    status_value=caller_number.status,
                    created_by=caller_number.created_by,
                    updated_by=caller_number.updated_by,
                    created_at=caller_number.created_at.isoformat() if caller_number.created_at else "",
                    updated_at=caller_number.updated_at.isoformat() if caller_number.updated_at else ""
                ) for caller_number in caller_numbers
            ],
            total=total,
            page=page,
            page_size=page_size
        )

    except Exception as e:
        logger.error(f"获取主叫号码列表失败: {e}")
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"获取主叫号码列表失败: {str(e)}"
        )

@router.post("/caller-numbers")
async def create_caller_number(
    caller_number_data: CallerNumberCreate,
    current_user: dict = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """创建主叫号码"""
    try:
        # 检查号码是否已存在
        existing_query = select(CallerNumber).where(CallerNumber.number == caller_number_data.number)
        existing_result = await db.execute(existing_query)
        if existing_result.scalar_one_or_none():
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail="号码已存在"
            )

        # 创建新号码
        caller_number = CallerNumber(
            number=caller_number_data.number,
            passwd=caller_number_data.passwd,
            domain=caller_number_data.domain,
            proxy=caller_number_data.proxy,
            remark=caller_number_data.remark,
            status=caller_number_data.status,
            created_by=current_user.get("username", ""),
            updated_by=current_user.get("username", "")
        )

        db.add(caller_number)
        await db.commit()
        await db.refresh(caller_number)

        return {
            "code": 200,
            "message": "创建成功",
            "data": caller_number.to_dict()
        }

    except HTTPException:
        raise
    except Exception as e:
        await db.rollback()
        logger.error(f"创建主叫号码失败: {e}")
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"创建主叫号码失败: {str(e)}"
        )

@router.put("/caller-numbers/{caller_number_id}")
async def update_caller_number(
    caller_number_id: int,
    caller_number_data: CallerNumberUpdate,
    current_user: dict = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """更新主叫号码"""
    try:
        # 获取要更新的号码
        query = select(CallerNumber).where(CallerNumber.id == caller_number_id)
        result = await db.execute(query)
        caller_number = result.scalar_one_or_none()

        if not caller_number:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail="主叫号码不存在"
            )

        # 检查号码是否被其他记录使用
        if caller_number.number != caller_number_data.number:
            existing_query = select(CallerNumber).where(
                and_(
                    CallerNumber.number == caller_number_data.number,
                    CallerNumber.id != caller_number_id
                )
            )
            existing_result = await db.execute(existing_query)
            if existing_result.scalar_one_or_none():
                raise HTTPException(
                    status_code=status.HTTP_400_BAD_REQUEST,
                    detail="号码已存在"
                )

        # 更新字段
        caller_number.number = caller_number_data.number
        if caller_number_data.passwd:  # 只有提供新密码时才更新
            caller_number.passwd = caller_number_data.passwd
        caller_number.domain = caller_number_data.domain
        caller_number.proxy = caller_number_data.proxy
        caller_number.remark = caller_number_data.remark
        caller_number.status = caller_number_data.status
        caller_number.updated_by = current_user.get("username", "")

        await db.commit()
        await db.refresh(caller_number)

        return {
            "code": 200,
            "message": "更新成功",
            "data": caller_number.to_dict()
        }

    except HTTPException:
        raise
    except Exception as e:
        await db.rollback()
        logger.error(f"更新主叫号码失败: {e}")
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"更新主叫号码失败: {str(e)}"
        )

@router.delete("/caller-numbers/{caller_number_id}")
async def delete_caller_number(
    caller_number_id: int,
    db: AsyncSession = Depends(get_db)
):
    """删除主叫号码"""
    try:
        # 获取要删除的号码
        query = select(CallerNumber).where(CallerNumber.id == caller_number_id)
        result = await db.execute(query)
        caller_number = result.scalar_one_or_none()

        if not caller_number:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail="主叫号码不存在"
            )

        await db.delete(caller_number)
        await db.commit()

        return {
            "code": 200,
            "message": "删除成功"
        }

    except HTTPException:
        raise
    except Exception as e:
        await db.rollback()
        logger.error(f"删除主叫号码失败: {e}")
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"删除主叫号码失败: {str(e)}"
        )

@router.get("/caller-numbers/{caller_number_id}")
async def get_caller_number(
    caller_number_id: int,
    db: AsyncSession = Depends(get_db)
):
    """获取单个主叫号码详情"""
    try:
        query = select(CallerNumber).where(CallerNumber.id == caller_number_id)
        result = await db.execute(query)
        caller_number = result.scalar_one_or_none()

        if not caller_number:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail="主叫号码不存在"
            )

        return {
            "code": 200,
            "message": "获取成功",
            "data": caller_number.to_dict()
        }

    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"获取主叫号码详情失败: {e}")
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"获取主叫号码详情失败: {str(e)}"
        )
