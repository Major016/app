"""
执行相关模型
"""

from sqlalchemy import Column, BigInteger, String, Integer, Text, DateTime, ForeignKey, JSON, func
from sqlalchemy.orm import relationship
from config.database import Base

class ExecutionStatus:
    """执行状态常量"""
    STOPPED = 0   # 已停止
    RUNNING = 1   # 执行中
    STOPPING = 2  # 停止中

    @classmethod
    def get_name(cls, value):
        names = {0: "已停止", 1: "执行中", 2: "停止中"}
        return names.get(value, "未知")

class ExecutionResult:
    """执行结果常量"""
    NOT_EXECUTED = 0  # 未执行
    QUEUED = 1        # 排队中
    EXECUTING = 2     # 执行中
    SUCCESS = 3       # 执行成功
    FAILED = 4        # 执行失败

    @classmethod
    def get_name(cls, value):
        names = {0: "未执行", 1: "排队中", 2: "执行中", 3: "执行成功", 4: "执行失败"}
        return names.get(value, "未知")

class StepResult:
    """步骤执行结果常量"""
    NOT_EXECUTED = 0  # 未执行
    SUCCESS = 1       # 执行成功
    FAILED = 2        # 执行失败

    @classmethod
    def get_name(cls, value):
        names = {0: "未执行", 1: "执行成功", 2: "执行失败"}
        return names.get(value, "未知")

class ExecutionSet(Base):
    """执行集模型"""
    __tablename__ = "execution_sets"

    id = Column(BigInteger, primary_key=True, autoincrement=True, comment="主键")
    set_name = Column(String(200), nullable=False, comment="执行集名称")
    status = Column(Integer, default=ExecutionStatus.STOPPED, nullable=False, comment="执行状态:0.已停止,1.执行中,2.停止中")
    remark = Column(Text, comment="备注")
    created_by = Column(String(64), nullable=False, default="", comment="创建人")
    updated_by = Column(String(64), nullable=False, default="", comment="更新人")
    created_at = Column(DateTime, server_default=func.now(), comment="创建时间")
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now(), comment="更新时间")

    # 关联用例
    cases = relationship("ExecutionSetCase", back_populates="execution_set", cascade="all, delete-orphan")
    # 关联执行历史
    histories = relationship("CaseExecutionHistory", back_populates="execution_set", cascade="all, delete-orphan")

    def to_dict(self):
        """转换为字典"""
        return {
            "id": self.id,
            "set_name": self.set_name,
            "status": ExecutionStatus.get_name(self.status),
            "remark": self.remark,
            "created_by": self.created_by,
            "updated_by": self.updated_by,
            "created_at": self.created_at.isoformat() if self.created_at else None,
            "updated_at": self.updated_at.isoformat() if self.updated_at else None,
        }

class ExecutionSetCase(Base):
    """执行集用例关联模型"""
    __tablename__ = "execution_set_cases"

    id = Column(BigInteger, primary_key=True, autoincrement=True, comment="主键")
    set_id = Column(BigInteger, ForeignKey("execution_sets.id"), nullable=False, comment="执行集ID")
    case_id = Column(BigInteger, ForeignKey("ivr_test_cases.id"), nullable=False, comment="用例ID")
    history_id = Column(BigInteger, ForeignKey("case_execution_history.id"), nullable=True, comment="最新执行历史ID")
    created_by = Column(String(64), nullable=False, default="", comment="创建人")
    updated_by = Column(String(64), nullable=False, default="", comment="更新人")
    created_at = Column(DateTime, server_default=func.now(), comment="创建时间")
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now(), comment="更新时间")

    # 关联
    execution_set = relationship("ExecutionSet", back_populates="cases")
    test_case = relationship("IVRTestCase")
    latest_history = relationship("CaseExecutionHistory", foreign_keys=[history_id])

class CaseExecutionHistory(Base):
    """用例执行历史模型"""
    __tablename__ = "case_execution_history"

    id = Column(BigInteger, primary_key=True, autoincrement=True, comment="主键")
    set_id = Column(BigInteger, ForeignKey("execution_sets.id"), nullable=False, comment="执行集ID")
    case_id = Column(BigInteger, ForeignKey("ivr_test_cases.id"), nullable=False, comment="用例ID")
    execution_result = Column(Integer, default=ExecutionResult.NOT_EXECUTED, nullable=False, comment="执行结果:0.未执行,1.排队中,2.执行中,3.执行成功,4.执行失败")
    executor = Column(String(64), comment="执行人")
    execution_duration = Column(Integer, comment="执行耗时(秒)")
    start_time = Column(DateTime, comment="执行开始时间")
    end_time = Column(DateTime, comment="执行结束时间")
    failure_reason = Column(Text, comment="失败原因")
    case_snapshot = Column(JSON, comment="用例快照(执行时的用例状态)")
    created_by = Column(String(64), nullable=False, default="", comment="创建人")
    updated_by = Column(String(64), nullable=False, default="", comment="更新人")
    created_at = Column(DateTime, server_default=func.now(), comment="创建时间")
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now(), comment="更新时间")

    # 关联
    execution_set = relationship("ExecutionSet", back_populates="histories")
    test_case = relationship("IVRTestCase")
    step_results = relationship("StepExecutionResult", back_populates="history", cascade="all, delete-orphan")
    
    def to_dict(self):
        """转换为字典"""
        return {
            "id": self.id,
            "set_id": self.set_id,
            "case_id": self.case_id,
            "execution_result": ExecutionResult.get_name(self.execution_result),
            "executor": self.executor,
            "execution_duration": self.execution_duration,
            "start_time": self.start_time.isoformat() if self.start_time else None,
            "end_time": self.end_time.isoformat() if self.end_time else None,
            "failure_reason": self.failure_reason,
            "case_snapshot": self.case_snapshot,
            "created_at": self.created_at.isoformat() if self.created_at else None,
            "updated_at": self.updated_at.isoformat() if self.updated_at else None,
        }

class StepExecutionResult(Base):
    """测试步骤执行结果模型"""
    __tablename__ = "step_execution_results"

    id = Column(BigInteger, primary_key=True, autoincrement=True, comment="主键")
    history_id = Column(BigInteger, ForeignKey("case_execution_history.id"), nullable=False, comment="执行历史ID")
    step_order = Column(Integer, nullable=False, comment="步骤序号")
    step_result = Column(Integer, default=StepResult.NOT_EXECUTED, nullable=False, comment="步骤执行结果:0.未执行,1.执行成功,2.执行失败")
    actual_result = Column(Text, comment="实际结果")
    oss_file_path = Column(String(500), comment="OSS文件路径")
    created_by = Column(String(64), nullable=False, default="", comment="创建人")
    updated_by = Column(String(64), nullable=False, default="", comment="更新人")
    created_at = Column(DateTime, server_default=func.now(), comment="创建时间")
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now(), comment="更新时间")

    # 关联
    history = relationship("CaseExecutionHistory", back_populates="step_results")

    def to_dict(self):
        """转换为字典"""
        return {
            "id": self.id,
            "history_id": self.history_id,
            "step_order": self.step_order,
            "step_result": StepResult.get_name(self.step_result),
            "actual_result": self.actual_result,
            "oss_file_path": self.oss_file_path,
            "created_at": self.created_at.isoformat() if self.created_at else None,
            "updated_at": self.updated_at.isoformat() if self.updated_at else None,
        }
