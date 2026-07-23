"""
IVR流程相关数据库模型
"""

from sqlalchemy import Column, String, Integer, Text, DateTime, func
from sqlalchemy.dialects.mysql import BIGINT
from config.database import Base


class IVRFlow(Base):
    """IVR流程表模型"""
    __tablename__ = "ivr_flows"

    id = Column(BIGINT, primary_key=True, autoincrement=True, comment="主键")
    tenant = Column(String(50), nullable=False, comment="租户")
    flow_key = Column(String(100), nullable=False, comment="流程Key")
    flow_name = Column(String(200), nullable=False, comment="流程名称")
    type = Column(String(20), nullable=False, comment="流程类型:MAIN/SUB")
    status = Column(String(20), nullable=False, comment="状态:RUNNING/STOPPED")
    last_version = Column(Integer, nullable=False, comment="最新版本号")
    deleted_flag = Column(Integer, default=0, nullable=False, comment="删除标志:0.未删除,1.已删除")
    created_at = Column(DateTime, server_default=func.now(), comment="创建时间")
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now(), comment="更新时间")

    def to_dict(self):
        """转换为字典"""
        return {
            "id": self.id,
            "tenant": self.tenant,
            "flow_key": self.flow_key,
            "flow_name": self.flow_name,
            "type": self.type,
            "status": self.status,
            "last_version": self.last_version,
            "deleted_flag": self.deleted_flag,
            "created_at": self.created_at.isoformat() if self.created_at else None,
            "updated_at": self.updated_at.isoformat() if self.updated_at else None,
        }


class IVRFlowVersion(Base):
    """IVR流程版本表模型"""
    __tablename__ = "ivr_flow_version"

    id = Column(BIGINT, primary_key=True, autoincrement=True, comment="主键")
    flow_version_key = Column(String(100), nullable=False, comment="流程版本Key")
    flow_key = Column(String(100), nullable=False, comment="流程Key")
    version = Column(Integer, nullable=False, comment="版本号")
    status = Column(String(20), nullable=False, comment="状态:RUNNING/STOPPED")
    raw_info = Column(Text, comment="流程图JSON数据")
    deleted_flag = Column(Integer, default=0, nullable=False, comment="删除标志:0.未删除,1.已删除")
    created_at = Column(DateTime, server_default=func.now(), comment="创建时间")
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now(), comment="更新时间")

    def to_dict(self):
        """转换为字典"""
        return {
            "id": self.id,
            "flow_version_key": self.flow_version_key,
            "flow_key": self.flow_key,
            "version": self.version,
            "status": self.status,
            "raw_info": self.raw_info,
            "deleted_flag": self.deleted_flag,
            "created_at": self.created_at.isoformat() if self.created_at else None,
            "updated_at": self.updated_at.isoformat() if self.updated_at else None,
        }
