"""
主叫号码模型
"""

from sqlalchemy import Column, BigInteger, String, Integer, DateTime, func
from config.database import Base

class CallerNumberStatus:
    """号码状态常量"""
    DISABLED = 0  # 禁用
    ENABLED = 1   # 启用

    @classmethod
    def get_name(cls, value):
        names = {0: "禁用", 1: "启用"}
        return names.get(value, "未知")

class CallerNumber(Base):
    """主叫号码模型"""
    __tablename__ = "caller_numbers"

    id = Column(BigInteger, primary_key=True, autoincrement=True, comment="主键")
    number = Column(String(20), unique=True, nullable=False, comment="号码")
    passwd = Column(String(255), nullable=False, comment="密码(加密)")
    domain = Column(String(255), nullable=False, comment="SIP域")
    proxy = Column(String(255), nullable=True, comment="SIP代理")
    remark = Column(String(255), nullable=True, comment="号码描述")
    status = Column(Integer, default=CallerNumberStatus.ENABLED, nullable=False, comment="状态:0.禁用,1.启用")
    created_by = Column(String(64), nullable=False, default="", comment="创建人")
    updated_by = Column(String(64), nullable=False, default="", comment="更新人")
    created_at = Column(DateTime, server_default=func.now(), comment="创建时间")
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now(), comment="更新时间")

    def to_dict(self):
        """转换为字典"""
        return {
            "id": self.id,
            "number": self.number,
            "passwd": self.passwd,  # SIP密码，明文返回
            "domain": self.domain,
            "proxy": self.proxy,
            "remark": self.remark,
            "status": CallerNumberStatus.get_name(self.status),
            "status_value": self.status,
            "created_by": self.created_by,
            "updated_by": self.updated_by,
            "created_at": self.created_at.isoformat() if self.created_at else None,
            "updated_at": self.updated_at.isoformat() if self.updated_at else None,
        }
