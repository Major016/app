"""
配置信息模型
"""

from sqlalchemy import Column, BigInteger, String, DateTime, func
from sqlalchemy.ext.declarative import declarative_base
from config.database import Base

class Config(Base):
    """配置信息表"""
    __tablename__ = "configs"

    id = Column(BigInteger, primary_key=True, autoincrement=True, comment="主键")
    conf_code = Column(String(60), nullable=False, unique=True, comment="配置参数code")
    conf_name = Column(String(60), nullable=False, comment="配置参数名称")
    conf_value = Column(String(255), nullable=True, comment="配置参数值")
    created_by = Column(String(64), nullable=False, default="", comment="创建人")
    updated_by = Column(String(64), nullable=False, default="", comment="更新人")
    created_at = Column(DateTime, nullable=False, default=func.now(), comment="创建时间")
    updated_at = Column(DateTime, nullable=False, default=func.now(), onupdate=func.now(), comment="更新时间")

    def to_dict(self):
        """转换为字典"""
        return {
            "id": self.id,
            "conf_code": self.conf_code,
            "conf_name": self.conf_name,
            "conf_value": self.conf_value,
            "created_by": self.created_by,
            "updated_by": self.updated_by,
            "created_at": self.created_at.isoformat() if self.created_at else None,
            "updated_at": self.updated_at.isoformat() if self.updated_at else None
        }

    @classmethod
    def get_sip_configs(cls):
        """获取SIP配置参数定义"""
        return [
            {
                "conf_code": "SIP_DOMAIN",
                "conf_name": "SIP域",
                "default_value": "kefu.shuhe.com",
                "description": "SIP服务器域名"
            },
            {
                "conf_code": "SIP_PROXY",
                "conf_name": "SIP代理",
                "default_value": "sip:172.19.10.65:5060",
                "description": "SIP代理服务器地址"
            },
            {
                "conf_code": "SIP_USER",
                "conf_name": "SIP用户名",
                "default_value": "18621869356",
                "description": "SIP账号用户名"
            },
            {
                "conf_code": "SIP_PASSWD",
                "conf_name": "SIP密码",
                "default_value": "1234",
                "description": "SIP账号密码"
            }
        ]
