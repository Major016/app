"""
用户模型
"""

from sqlalchemy import Column, BigInteger, String, Integer, DateTime, func
from sqlalchemy.orm import relationship
from config.database import Base

class UserStatus:
    """用户状态常量"""
    INACTIVE = 0  # 离职
    ACTIVE = 1    # 在职

    @classmethod
    def get_name(cls, value):
        names = {0: "离职", 1: "在职"}
        return names.get(value, "未知")

class UserRole:
    """用户角色常量"""
    ADMIN = 0  # 管理员
    USER = 1   # 普通用户

    @classmethod
    def get_name(cls, value):
        names = {0: "管理员", 1: "普通用户"}
        return names.get(value, "未知")

class User(Base):
    """用户模型"""
    __tablename__ = "users"

    id = Column(BigInteger, primary_key=True, autoincrement=True, comment="主键")
    username = Column(String(60), unique=True, nullable=False, comment="用户名")
    password = Column(String(255), nullable=False, comment="密码(加密)")
    organization = Column(String(200), nullable=False, comment="组织机构")
    status = Column(Integer, default=UserStatus.ACTIVE, nullable=False, comment="状态:0.离职,1.在职")
    role = Column(Integer, default=UserRole.USER, nullable=False, comment="角色:0.管理员,1.普通用户")
    created_by = Column(String(64), nullable=False, default="", comment="创建人")
    updated_by = Column(String(64), nullable=False, default="", comment="更新人")
    created_at = Column(DateTime, server_default=func.now(), comment="创建时间")
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now(), comment="更新时间")
    
    def to_dict(self):
        """转换为字典"""
        return {
            "id": self.id,
            "username": self.username,
            "organization": self.organization,
            "status": UserStatus.get_name(self.status),
            "role": UserRole.get_name(self.role),
            "created_by": self.created_by,
            "updated_by": self.updated_by,
            "created_at": self.created_at.isoformat() if self.created_at else None,
            "updated_at": self.updated_at.isoformat() if self.updated_at else None,
        }
