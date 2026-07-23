"""
配置管理API路由
"""

from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select, and_
from typing import List, Dict, Any
from pydantic import BaseModel

from config.database import get_db
from models.config import Config
from utils.auth import get_current_user

router = APIRouter(prefix="/configs", tags=["配置管理"])

class ConfigUpdateRequest(BaseModel):
    """配置更新请求"""
    conf_value: str

class SipConfigRequest(BaseModel):
    """SIP配置请求"""
    sip_domain: str
    sip_proxy: str
    sip_user: str
    sip_passwd: str

@router.get("/sip", summary="获取SIP配置")
async def get_sip_configs(
    current_user: dict = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """获取SIP配置参数"""
    try:
        # 获取SIP配置定义
        sip_config_defs = Config.get_sip_configs()
        
        # 查询数据库中的配置值
        conf_codes = [item["conf_code"] for item in sip_config_defs]
        stmt = select(Config).where(Config.conf_code.in_(conf_codes))
        result = await db.execute(stmt)
        existing_configs = {config.conf_code: config for config in result.scalars().all()}
        
        # 构建返回数据
        configs = {}
        for config_def in sip_config_defs:
            conf_code = config_def["conf_code"]
            if conf_code in existing_configs:
                # 使用数据库中的值
                configs[conf_code] = existing_configs[conf_code].conf_value
            else:
                # 使用默认值
                configs[conf_code] = config_def["default_value"]
        
        return {
            "sip_domain": configs.get("SIP_DOMAIN", ""),
            "sip_proxy": configs.get("SIP_PROXY", ""),
            "sip_user": configs.get("SIP_USER", ""),
            "sip_passwd": configs.get("SIP_PASSWD", "")
        }
        
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"获取SIP配置失败: {str(e)}"
        )

@router.put("/sip", summary="更新SIP配置")
async def update_sip_configs(
    request: SipConfigRequest,
    current_user: dict = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """更新SIP配置参数"""
    try:
        # 检查用户权限
        if current_user.get("role") != "管理员":
            raise HTTPException(
                status_code=status.HTTP_403_FORBIDDEN,
                detail="只有管理员可以修改配置"
            )
        
        # SIP配置映射
        sip_configs = [
            {"conf_code": "SIP_DOMAIN", "conf_name": "SIP域", "conf_value": request.sip_domain},
            {"conf_code": "SIP_PROXY", "conf_name": "SIP代理", "conf_value": request.sip_proxy},
            {"conf_code": "SIP_USER", "conf_name": "SIP用户名", "conf_value": request.sip_user},
            {"conf_code": "SIP_PASSWD", "conf_name": "SIP密码", "conf_value": request.sip_passwd}
        ]
        
        username = current_user.get("username", "")
        
        for config_item in sip_configs:
            conf_code = config_item["conf_code"]
            
            # 查询是否已存在
            stmt = select(Config).where(Config.conf_code == conf_code)
            result = await db.execute(stmt)
            existing_config = result.scalar_one_or_none()
            
            if existing_config:
                # 更新现有配置
                existing_config.conf_value = config_item["conf_value"]
                existing_config.updated_by = username
            else:
                # 创建新配置
                new_config = Config(
                    conf_code=conf_code,
                    conf_name=config_item["conf_name"],
                    conf_value=config_item["conf_value"],
                    created_by=username,
                    updated_by=username
                )
                db.add(new_config)
        
        await db.commit()
        
        return {"message": "SIP配置更新成功"}
        
    except HTTPException:
        raise
    except Exception as e:
        await db.rollback()
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"更新SIP配置失败: {str(e)}"
        )

@router.get("/", summary="获取所有配置")
async def get_all_configs(
    current_user: dict = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """获取所有配置参数"""
    try:
        stmt = select(Config).order_by(Config.conf_code)
        result = await db.execute(stmt)
        configs = result.scalars().all()
        
        return [config.to_dict() for config in configs]
        
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"获取配置失败: {str(e)}"
        )

@router.get("/{conf_code}", summary="获取单个配置")
async def get_config(
    conf_code: str,
    current_user: dict = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """获取单个配置参数"""
    try:
        stmt = select(Config).where(Config.conf_code == conf_code)
        result = await db.execute(stmt)
        config = result.scalar_one_or_none()
        
        if not config:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"配置参数 {conf_code} 不存在"
            )
        
        return config.to_dict()
        
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"获取配置失败: {str(e)}"
        )

@router.put("/{conf_code}", summary="更新单个配置")
async def update_config(
    conf_code: str,
    request: ConfigUpdateRequest,
    current_user: dict = Depends(get_current_user),
    db: AsyncSession = Depends(get_db)
):
    """更新单个配置参数"""
    try:
        # 检查用户权限
        if current_user.get("role") != "管理员":
            raise HTTPException(
                status_code=status.HTTP_403_FORBIDDEN,
                detail="只有管理员可以修改配置"
            )
        
        stmt = select(Config).where(Config.conf_code == conf_code)
        result = await db.execute(stmt)
        config = result.scalar_one_or_none()
        
        if not config:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"配置参数 {conf_code} 不存在"
            )
        
        config.conf_value = request.conf_value
        config.updated_by = current_user.get("username", "")
        
        await db.commit()
        
        return {"message": f"配置参数 {conf_code} 更新成功"}
        
    except HTTPException:
        raise
    except Exception as e:
        await db.rollback()
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"更新配置失败: {str(e)}"
        )
