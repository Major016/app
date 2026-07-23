"""
执行历史路由
"""

from fastapi import APIRouter, Depends, HTTPException, status, Query
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select, and_, func
from sqlalchemy.orm import selectinload
from typing import List, Optional
from pydantic import BaseModel

from config.database import get_db
from models.execution import CaseExecutionHistory, StepExecutionResult, ExecutionResult, StepResult

router = APIRouter(prefix="/execution-history", tags=["execution-history"])

class ExecutionHistoryListResponse(BaseModel):
    """执行历史列表响应"""
    items: List[dict]
    total: int
    page: int
    page_size: int

@router.get("/", response_model=ExecutionHistoryListResponse)
async def get_execution_history_list(
    set_id: Optional[int] = Query(None, description="执行集ID"),
    case_code: Optional[str] = Query(None, description="用例编号"),
    case_name: Optional[str] = Query(None, description="用例名称"),
    priority: Optional[str] = Query(None, description="优先级"),
    execution_result: Optional[str] = Query(None, description="执行结果"),
    page: int = Query(1, ge=1, description="页码"),
    page_size: int = Query(20, ge=1, le=100, description="每页大小"),
    db: AsyncSession = Depends(get_db)
):
    """获取执行历史列表"""
    from models.test_case import IVRTestCase

    # 构建查询条件
    conditions = []

    if set_id:
        conditions.append(CaseExecutionHistory.set_id == set_id)
    if case_code:
        conditions.append(IVRTestCase.case_code == case_code)
    if case_name:
        conditions.append(IVRTestCase.case_name.like(f"%{case_name}%"))
    if priority:
        conditions.append(IVRTestCase.priority == priority)
    if execution_result:
        # 将字符串转换为对应的枚举值
        result_mapping = {
            '未执行': ExecutionResult.NOT_EXECUTED,
            '排队中': ExecutionResult.QUEUED,
            '执行中': ExecutionResult.EXECUTING,
            '执行成功': ExecutionResult.SUCCESS,
            '执行失败': ExecutionResult.FAILED
        }
        if execution_result in result_mapping:
            conditions.append(CaseExecutionHistory.execution_result == result_mapping[execution_result])

    # 构建查询，关联用例表
    base_stmt = select(CaseExecutionHistory).join(IVRTestCase, CaseExecutionHistory.case_id == IVRTestCase.id)
    if conditions:
        base_stmt = base_stmt.where(and_(*conditions))

    # 获取总数
    count_stmt = select(func.count(CaseExecutionHistory.id)).join(IVRTestCase, CaseExecutionHistory.case_id == IVRTestCase.id)
    if conditions:
        count_stmt = count_stmt.where(and_(*conditions))

    count_result = await db.execute(count_stmt)
    total = count_result.scalar()

    # 获取分页数据，包含用例信息
    stmt = (
        base_stmt
        .options(selectinload(CaseExecutionHistory.test_case))
        .order_by(IVRTestCase.case_name.asc())
        .offset((page - 1) * page_size)
        .limit(page_size)
    )

    result = await db.execute(stmt)
    histories = result.scalars().all()

    # 转换为字典
    items = []
    for history in histories:
        item = history.to_dict()

        # 添加用例信息
        if history.test_case:
            item['case_code'] = history.test_case.case_code
            item['case_name'] = history.test_case.case_name
            item['priority'] = history.test_case.priority

        # 格式化执行时间字段
        item['execution_start_time'] = history.start_time.isoformat() if history.start_time else None
        item['execution_end_time'] = history.end_time.isoformat() if history.end_time else None
        item['executed_by'] = history.executor
        item['failure_reason'] = history.failure_reason

        # 格式化执行耗时
        if history.start_time and history.end_time:
            duration = (history.end_time - history.start_time).total_seconds()
            item['execution_duration'] = int(duration)
        else:
            item['execution_duration'] = history.execution_duration

        items.append(item)

    return ExecutionHistoryListResponse(
        items=items,
        total=total,
        page=page,
        page_size=page_size
    )

@router.get("/{history_id}")
async def get_execution_history(
    history_id: int,
    db: AsyncSession = Depends(get_db)
):
    """获取执行历史详情"""
    stmt = (
        select(CaseExecutionHistory)
        .options(selectinload(CaseExecutionHistory.step_results))
        .where(CaseExecutionHistory.id == history_id)
    )
    result = await db.execute(stmt)
    history = result.scalar_one_or_none()
    
    if not history:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="执行历史不存在"
        )
    
    return history.to_dict()

@router.get("/{history_id}/steps")
async def get_step_results(
    history_id: int,
    db: AsyncSession = Depends(get_db)
):
    """获取步骤执行结果"""
    # 先检查执行历史是否存在
    history_stmt = select(CaseExecutionHistory).where(CaseExecutionHistory.id == history_id)
    history_result = await db.execute(history_stmt)
    history = history_result.scalar_one_or_none()
    
    if not history:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="执行历史不存在"
        )
    
    # 查询步骤结果
    stmt = (
        select(StepExecutionResult)
        .where(StepExecutionResult.history_id == history_id)
        .order_by(StepExecutionResult.step_order)
    )
    result = await db.execute(stmt)
    step_results = result.scalars().all()
    
    return {
        "items": [step.to_dict() for step in step_results],
        "total": len(step_results)
    }
