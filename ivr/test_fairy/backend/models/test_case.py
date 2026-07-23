"""
测试用例相关模型
"""

from sqlalchemy import Column, BigInteger, String, Integer, Text, DateTime, ForeignKey, func
from sqlalchemy.orm import relationship
from config.database import Base

class Priority:
    """优先级常量"""
    P0 = 0
    P1 = 1
    P2 = 2

    @classmethod
    def get_name(cls, value):
        names = {0: "P0", 1: "P1", 2: "P2"}
        return names.get(value, "未知")

class CaseStatus:
    """用例状态常量"""
    DISABLED = 0  # 禁用
    ENABLED = 1   # 启用

    @classmethod
    def get_name(cls, value):
        names = {0: "禁用", 1: "启用"}
        return names.get(value, "未知")

class StepAction:
    """测试步骤动作常量"""
    DIAL = 0    # 拨号
    PRESS = 1   # 按键
    HANGUP = 2  # 挂断

    @classmethod
    def get_name(cls, value):
        names = {0: "拨号", 1: "按键", 2: "挂断"}
        return names.get(value, "未知")

class IVRTestCase(Base):
    """IVR测试用例模型"""
    __tablename__ = "ivr_test_cases"

    id = Column(BigInteger, primary_key=True, autoincrement=True, comment="主键")
    case_code = Column(String(50), unique=True, nullable=False, comment="用例编号")
    case_name = Column(String(200), nullable=False, comment="用例名称")
    priority = Column(Integer, default=Priority.P0, nullable=False, comment="优先级:0.P0,1.P1,2.P2")
    status = Column(Integer, default=CaseStatus.ENABLED, nullable=False, comment="状态:0.禁用,1.启用")
    precondition = Column(Text, comment="用例描述")
    created_by = Column(String(64), nullable=False, default="", comment="创建人")
    updated_by = Column(String(64), nullable=False, default="", comment="更新人")
    created_at = Column(DateTime, server_default=func.now(), comment="创建时间")
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now(), comment="更新时间")

    # 关联测试步骤
    steps = relationship("IVRTestStep", back_populates="test_case", cascade="all, delete-orphan")

    def to_dict(self):
        """转换为字典"""
        return {
            "id": self.id,
            "case_code": self.case_code,
            "case_name": self.case_name,
            "priority": Priority.get_name(self.priority),
            "status": CaseStatus.get_name(self.status),
            "precondition": self.precondition,
            "created_by": self.created_by,
            "updated_by": self.updated_by,
            "created_at": self.created_at.isoformat() if self.created_at else None,
            "updated_at": self.updated_at.isoformat() if self.updated_at else None,
            "steps": [step.to_dict() for step in self.steps] if self.steps else []
        }

class IVRTestStep(Base):
    """IVR测试步骤模型"""
    __tablename__ = "ivr_test_steps"

    id = Column(BigInteger, primary_key=True, autoincrement=True, comment="主键")
    case_id = Column(BigInteger, ForeignKey("ivr_test_cases.id"), nullable=False, comment="用例ID")
    step_order = Column(Integer, nullable=False, comment="步骤序号")
    action = Column(Integer, default=StepAction.DIAL, nullable=False, comment="动作:0.拨号,1.按键,2.挂断")
    value = Column(String(500), comment="值")
    expected_value = Column(String(500), comment="预期值")
    wait_duration = Column(Integer, default=5, comment="等待时间(秒)")
    created_by = Column(String(64), nullable=False, default="", comment="创建人")
    updated_by = Column(String(64), nullable=False, default="", comment="更新人")
    created_at = Column(DateTime, server_default=func.now(), comment="创建时间")
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now(), comment="更新时间")

    # 关联测试用例
    test_case = relationship("IVRTestCase", back_populates="steps")

    def to_dict(self):
        """转换为字典"""
        return {
            "id": self.id,
            "case_id": self.case_id,
            "step_order": self.step_order,
            "action": StepAction.get_name(self.action),
            "value": self.value,
            "expected_value": self.expected_value,
            "wait_duration": self.wait_duration,
            "created_at": self.created_at.isoformat() if self.created_at else None,
            "updated_at": self.updated_at.isoformat() if self.updated_at else None,
        }
