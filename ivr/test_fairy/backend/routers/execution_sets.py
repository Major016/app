"""
执行集管理路由
"""

from fastapi import APIRouter, Depends, HTTPException, status, Query, BackgroundTasks
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select, func, and_, delete, text
from sqlalchemy.orm import selectinload
from pydantic import BaseModel, validator
from typing import Optional, List
from datetime import datetime
import os
import logging

logger = logging.getLogger(__name__)

from config.database import get_db
from models.execution import ExecutionSet, ExecutionSetCase, CaseExecutionHistory, StepExecutionResult, ExecutionStatus, ExecutionResult
from models.test_case import IVRTestCase


router = APIRouter()

class ExecutionSetCreate(BaseModel):
    """执行集创建"""
    set_name: str
    status: Optional[str] = "停止中"
    remark: Optional[str] = None
    case_ids: Optional[List[int]] = []

    @validator('set_name')
    def validate_set_name(cls, v):
        if len(v) > 200:
            raise ValueError('执行集名称长度不能超过200个字符')
        return v

class ExecutionSetUpdate(BaseModel):
    """执行集更新"""
    set_name: str
    remark: Optional[str] = None
    
    @validator('set_name')
    def validate_set_name(cls, v):
        if len(v) > 200:
            raise ValueError('执行集名称长度不能超过200个字符')
        return v

class ExecutionSetResponse(BaseModel):
    """执行集响应"""
    id: int
    set_name: str
    status: str
    remark: Optional[str]
    created_by: str
    updated_by: str
    created_at: str
    updated_at: str
    execution_result: dict  # 包含成功、失败、未执行的统计

class ExecutionSetListResponse(BaseModel):
    """执行集列表响应"""
    items: List[ExecutionSetResponse]
    total: int
    page: int
    page_size: int

class AddCasesRequest(BaseModel):
    """添加用例请求"""
    case_ids: List[int]

class ExecuteCasesRequest(BaseModel):
    """执行用例请求"""
    case_ids: Optional[List[int]] = None  # 如果为空则执行全部

@router.get("/", response_model=ExecutionSetListResponse)
async def get_execution_sets(
    set_name: Optional[str] = Query(None, description="执行集名称模糊查询"),
    status: Optional[str] = Query(None, description="执行状态"),
    created_by: Optional[str] = Query(None, description="创建人模糊查询"),
    created_start: Optional[datetime] = Query(None, description="创建时间开始"),
    created_end: Optional[datetime] = Query(None, description="创建时间结束"),
    updated_start: Optional[datetime] = Query(None, description="更新时间开始"),
    updated_end: Optional[datetime] = Query(None, description="更新时间结束"),
    page: int = Query(1, ge=1, description="页码"),
    page_size: int = Query(20, ge=1, le=100, description="每页大小"),
    sort_by: str = Query("updated_at", description="排序字段"),
    sort_order: str = Query("desc", description="排序方向"),
    db: AsyncSession = Depends(get_db)
):
    """查询执行集列表"""
    # 构建查询条件
    conditions = []
    if set_name:
        conditions.append(ExecutionSet.set_name.like(f"%{set_name}%"))
    if status:
        # 状态映射：中文状态名称 -> 数字状态值
        status_map = {
            "已停止": ExecutionStatus.STOPPED,
            "执行中": ExecutionStatus.RUNNING,
            "停止中": ExecutionStatus.STOPPING
        }
        status_value = status_map.get(status)
        if status_value is not None:
            conditions.append(ExecutionSet.status == status_value)
    if created_by:
        conditions.append(ExecutionSet.created_by.like(f"%{created_by}%"))
    if created_start:
        conditions.append(ExecutionSet.created_at >= created_start)
    if created_end:
        conditions.append(ExecutionSet.created_at <= created_end)
    if updated_start:
        conditions.append(ExecutionSet.updated_at >= updated_start)
    if updated_end:
        conditions.append(ExecutionSet.updated_at <= updated_end)
    
    # 查询总数
    count_stmt = select(func.count(ExecutionSet.id))
    if conditions:
        count_stmt = count_stmt.where(and_(*conditions))
    
    count_result = await db.execute(count_stmt)
    total = count_result.scalar()
    
    # 构建排序
    order_column = getattr(ExecutionSet, sort_by, ExecutionSet.updated_at)
    if sort_order.lower() == "asc":
        order_clause = order_column.asc()
    else:
        order_clause = order_column.desc()
    
    # 查询数据
    stmt = select(ExecutionSet).order_by(order_clause)
    if conditions:
        stmt = stmt.where(and_(*conditions))
    
    stmt = stmt.offset((page - 1) * page_size).limit(page_size)
    result = await db.execute(stmt)
    execution_sets = result.scalars().all()
    
    # 获取每个执行集的执行结果统计
    items = []
    for exec_set in execution_sets:
        # 统计执行结果 - 基于最新的执行历史记录
        # 分为5个状态：未执行、排队中、执行中、执行成功、执行失败
        from sqlalchemy import case, and_

        # 使用子查询获取每个用例的最新执行历史（兼容MySQL 5.7）
        latest_history_subq = select(
            CaseExecutionHistory.case_id,
            func.max(CaseExecutionHistory.created_at).label('max_created_at')
        ).where(CaseExecutionHistory.set_id == exec_set.id).group_by(CaseExecutionHistory.case_id).subquery()

        # 关联获取最新执行结果
        latest_history = select(
            CaseExecutionHistory.case_id,
            CaseExecutionHistory.execution_result
        ).select_from(
            CaseExecutionHistory.__table__.join(
                latest_history_subq,
                and_(
                    CaseExecutionHistory.case_id == latest_history_subq.c.case_id,
                    CaseExecutionHistory.created_at == latest_history_subq.c.max_created_at
                )
            )
        ).where(CaseExecutionHistory.set_id == exec_set.id).subquery()

        stats_stmt = select(
            func.count(ExecutionSetCase.id).label('total'),
            # 未执行：没有执行历史记录
            func.sum(case((latest_history.c.execution_result == None, 1), else_=0)).label('not_executed'),
            # 排队中：execution_result = 1
            func.sum(case((latest_history.c.execution_result == ExecutionResult.QUEUED, 1), else_=0)).label('queued'),
            # 执行中：execution_result = 2
            func.sum(case((latest_history.c.execution_result == ExecutionResult.EXECUTING, 1), else_=0)).label('executing'),
            # 执行成功：execution_result = 3
            func.sum(case((latest_history.c.execution_result == ExecutionResult.SUCCESS, 1), else_=0)).label('success'),
            # 执行失败：execution_result = 4
            func.sum(case((latest_history.c.execution_result == ExecutionResult.FAILED, 1), else_=0)).label('failed')
        ).select_from(
            ExecutionSetCase.__table__.outerjoin(
                latest_history,
                ExecutionSetCase.case_id == latest_history.c.case_id
            )
        ).where(ExecutionSetCase.set_id == exec_set.id)

        stats_result = await db.execute(stats_stmt)
        stats = stats_result.first()

        total_cases = int(stats.total or 0)
        not_executed_count = int(stats.not_executed or 0)
        queued_count = int(stats.queued or 0)
        executing_count = int(stats.executing or 0)
        success_count = int(stats.success or 0)
        failed_count = int(stats.failed or 0)
        
        # 构建执行结果统计，包含5个状态的详细信息
        execution_result = {
            "total": total_cases,
            "not_executed": not_executed_count,
            "queued": queued_count,
            "executing": executing_count,
            "success": success_count,
            "failed": failed_count,
            # 百分比计算
            "not_executed_rate": round(not_executed_count / total_cases * 100, 2) if total_cases > 0 else 0,
            "queued_rate": round(queued_count / total_cases * 100, 2) if total_cases > 0 else 0,
            "executing_rate": round(executing_count / total_cases * 100, 2) if total_cases > 0 else 0,
            "success_rate": round(success_count / total_cases * 100, 2) if total_cases > 0 else 0,
            "failed_rate": round(failed_count / total_cases * 100, 2) if total_cases > 0 else 0,
            # 进度条显示用的数据
            "progress_data": [
                {"status": "未执行", "count": not_executed_count, "rate": round(not_executed_count / total_cases * 100, 2) if total_cases > 0 else 0, "color": "#909399"},
                {"status": "排队中", "count": queued_count, "rate": round(queued_count / total_cases * 100, 2) if total_cases > 0 else 0, "color": "#E6A23C"},
                {"status": "执行中", "count": executing_count, "rate": round(executing_count / total_cases * 100, 2) if total_cases > 0 else 0, "color": "#409EFF"},
                {"status": "执行成功", "count": success_count, "rate": round(success_count / total_cases * 100, 2) if total_cases > 0 else 0, "color": "#67C23A"},
                {"status": "执行失败", "count": failed_count, "rate": round(failed_count / total_cases * 100, 2) if total_cases > 0 else 0, "color": "#F56C6C"}
            ]
        }
        
        items.append(ExecutionSetResponse(
            id=exec_set.id,
            set_name=exec_set.set_name,
            status=ExecutionStatus.get_name(exec_set.status),
            remark=exec_set.remark,
            created_by=exec_set.created_by,
            updated_by=exec_set.updated_by,
            created_at=exec_set.created_at.isoformat(),
            updated_at=exec_set.updated_at.isoformat(),
            execution_result=execution_result
        ))
    
    return ExecutionSetListResponse(
        items=items,
        total=total,
        page=page,
        page_size=page_size
    )

@router.post("/", response_model=dict)
async def create_execution_set(
    set_data: ExecutionSetCreate,
    current_user: dict = Depends(lambda: {"sub": "admin"}),  # 临时处理
    db: AsyncSession = Depends(get_db)
):
    """创建执行集"""
    # 创建执行集
    new_set = ExecutionSet(
        set_name=set_data.set_name,
        status=set_data.status or "停止中",
        remark=set_data.remark,
        created_by=current_user["sub"],
        updated_by=current_user["sub"]
    )

    db.add(new_set)
    await db.commit()
    await db.refresh(new_set)

    # 如果有选择的用例，创建关联关系
    if set_data.case_ids:
        from models.test_case import IVRTestCase

        # 查询选中的用例
        case_stmt = select(IVRTestCase).where(IVRTestCase.id.in_(set_data.case_ids))
        case_result = await db.execute(case_stmt)
        test_cases = case_result.scalars().all()

        # 创建执行集用例关联
        for test_case in test_cases:
            case_relation = ExecutionSetCase(
                set_id=new_set.id,
                case_id=test_case.id,
                created_by=current_user["sub"],
                updated_by=current_user["sub"]
            )
            db.add(case_relation)

        await db.commit()

    return {
        "message": "执行集创建成功",
        "set_id": new_set.id
    }

@router.post("/{set_id}/cases", response_model=dict)
async def add_cases_to_execution_set(
    set_id: int,
    case_data: dict,
    current_user: dict = Depends(lambda: {"sub": "admin"}),  # 临时处理
    db: AsyncSession = Depends(get_db)
):
    """添加用例到执行集"""
    # 检查执行集是否存在
    set_stmt = select(ExecutionSet).where(ExecutionSet.id == set_id)
    set_result = await db.execute(set_stmt)
    execution_set = set_result.scalar_one_or_none()

    if not execution_set:
        raise HTTPException(status_code=404, detail="执行集不存在")

    # 检查执行集状态
    if execution_set.status == "执行中":
        raise HTTPException(status_code=400, detail="当前执行集正处于执行中，请稍后操作或停止执行后再操作！")

    case_ids = case_data.get("case_ids", [])
    if not case_ids:
        raise HTTPException(status_code=400, detail="请选择要添加的用例")

    # 查询选中的用例
    from models.test_case import IVRTestCase
    case_stmt = select(IVRTestCase).where(IVRTestCase.id.in_(case_ids))
    case_result = await db.execute(case_stmt)
    test_cases = case_result.scalars().all()

    if len(test_cases) != len(case_ids):
        raise HTTPException(status_code=400, detail="部分用例不存在")

    # 检查是否已经存在关联
    existing_stmt = select(ExecutionSetCase).where(
        and_(
            ExecutionSetCase.set_id == set_id,
            ExecutionSetCase.case_id.in_(case_ids)
        )
    )
    existing_result = await db.execute(existing_stmt)
    existing_cases = existing_result.scalars().all()

    if existing_cases:
        existing_case_ids = [case.case_id for case in existing_cases]
        raise HTTPException(status_code=400, detail=f"部分用例已存在于执行集中，请重新选择")

    # 创建执行集用例关联
    added_count = 0
    for test_case in test_cases:
        case_relation = ExecutionSetCase(
            set_id=set_id,
            case_id=test_case.id,
            created_by=current_user["sub"],
            updated_by=current_user["sub"]
        )
        db.add(case_relation)
        added_count += 1

    await db.commit()

    return {
        "message": f"成功添加 {added_count} 个用例到执行集",
        "added_count": added_count
    }

# 第一个执行API定义已删除，使用下面更完整的版本


@router.get("/{set_id}")
async def get_execution_set(set_id: int, db: AsyncSession = Depends(get_db)):
    """获取执行集详情"""
    try:
        # 获取执行集基本信息
        exec_set = await db.get(ExecutionSet, set_id)
        if not exec_set:
            raise HTTPException(status_code=404, detail="执行集不存在")

        # 获取执行统计 - 基于最新的执行历史记录
        from sqlalchemy import case, and_

        # 使用子查询获取每个用例的最新执行历史（兼容MySQL 5.7）
        latest_history_subq = select(
            CaseExecutionHistory.case_id,
            func.max(CaseExecutionHistory.created_at).label('max_created_at')
        ).where(CaseExecutionHistory.set_id == set_id).group_by(CaseExecutionHistory.case_id).subquery()

        # 关联获取最新执行结果
        latest_history = select(
            CaseExecutionHistory.case_id,
            CaseExecutionHistory.execution_result
        ).select_from(
            CaseExecutionHistory.__table__.join(
                latest_history_subq,
                and_(
                    CaseExecutionHistory.case_id == latest_history_subq.c.case_id,
                    CaseExecutionHistory.created_at == latest_history_subq.c.max_created_at
                )
            )
        ).where(CaseExecutionHistory.set_id == set_id).subquery()

        stats_stmt = select(
            func.count(ExecutionSetCase.id).label('total'),
            # 未执行：没有执行历史记录
            func.sum(case((latest_history.c.execution_result == None, 1), else_=0)).label('not_executed'),
            # 排队中：execution_result = 1
            func.sum(case((latest_history.c.execution_result == ExecutionResult.QUEUED, 1), else_=0)).label('queued'),
            # 执行中：execution_result = 2
            func.sum(case((latest_history.c.execution_result == ExecutionResult.EXECUTING, 1), else_=0)).label('executing'),
            # 执行成功：execution_result = 3
            func.sum(case((latest_history.c.execution_result == ExecutionResult.SUCCESS, 1), else_=0)).label('success'),
            # 执行失败：execution_result = 4
            func.sum(case((latest_history.c.execution_result == ExecutionResult.FAILED, 1), else_=0)).label('failed')
        ).select_from(
            ExecutionSetCase.__table__.outerjoin(
                latest_history,
                ExecutionSetCase.case_id == latest_history.c.case_id
            )
        ).where(ExecutionSetCase.set_id == set_id)

        stats_result = await db.execute(stats_stmt)
        stats_row = stats_result.first()

        total_cases = int(stats_row.total or 0)
        not_executed_count = int(stats_row.not_executed or 0)
        queued_count = int(stats_row.queued or 0)
        executing_count = int(stats_row.executing or 0)
        success_count = int(stats_row.success or 0)
        failed_count = int(stats_row.failed or 0)

        # 构建执行结果统计，包含5个状态的详细信息
        execution_result = {
            "total": total_cases,
            "not_executed": not_executed_count,
            "queued": queued_count,
            "executing": executing_count,
            "success": success_count,
            "failed": failed_count,
            # 百分比计算
            "not_executed_rate": round(not_executed_count / total_cases * 100, 2) if total_cases > 0 else 0,
            "queued_rate": round(queued_count / total_cases * 100, 2) if total_cases > 0 else 0,
            "executing_rate": round(executing_count / total_cases * 100, 2) if total_cases > 0 else 0,
            "success_rate": round(success_count / total_cases * 100, 2) if total_cases > 0 else 0,
            "failed_rate": round(failed_count / total_cases * 100, 2) if total_cases > 0 else 0,
            # 进度条显示用的数据
            "progress_data": [
                {"status": "未执行", "count": not_executed_count, "rate": round(not_executed_count / total_cases * 100, 2) if total_cases > 0 else 0, "color": "#909399"},
                {"status": "排队中", "count": queued_count, "rate": round(queued_count / total_cases * 100, 2) if total_cases > 0 else 0, "color": "#E6A23C"},
                {"status": "执行中", "count": executing_count, "rate": round(executing_count / total_cases * 100, 2) if total_cases > 0 else 0, "color": "#409EFF"},
                {"status": "执行成功", "count": success_count, "rate": round(success_count / total_cases * 100, 2) if total_cases > 0 else 0, "color": "#67C23A"},
                {"status": "执行失败", "count": failed_count, "rate": round(failed_count / total_cases * 100, 2) if total_cases > 0 else 0, "color": "#F56C6C"}
            ]
        }

        # 转换状态
        status_map = {0: "已停止", 1: "执行中", 2: "停止中"}
        status_name = status_map.get(exec_set.status, "未知")

        # 构建返回数据
        return {
            "id": exec_set.id,
            "set_name": exec_set.set_name,
            "remark": exec_set.remark,
            "status": status_name,
            "created_by": exec_set.created_by,
            "updated_by": exec_set.updated_by,
            "created_at": exec_set.created_at.isoformat() if exec_set.created_at else None,
            "updated_at": exec_set.updated_at.isoformat() if exec_set.updated_at else None,
            "execution_result": execution_result
        }

    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"获取执行集详情失败: {e}")
        raise HTTPException(status_code=500, detail=f"获取执行集详情失败: {str(e)}")


@router.post("/{set_id}/stop", response_model=dict)
async def stop_execution(
    set_id: int,
    current_user: dict = Depends(lambda: {"sub": "admin"}),
    db: AsyncSession = Depends(get_db)
):
    """停止执行"""
    from services.execution_engine_v1 import execution_engine

    # 检查执行集是否存在
    set_stmt = select(ExecutionSet).where(ExecutionSet.id == set_id)
    set_result = await db.execute(set_stmt)
    execution_set = set_result.scalar_one_or_none()

    if not execution_set:
        raise HTTPException(status_code=404, detail="执行集不存在")

    # 检查执行集状态
    if execution_set.status != 1:  # 1: 执行中
        status_name = {0: "已停止", 1: "执行中", 2: "停止中"}.get(execution_set.status, "未知")
        raise HTTPException(status_code=400, detail=f"当前执行集状态为'{status_name}'，无法停止")

    # 停止执行
    success = execution_engine.stop_execution(set_id)

    if success:
        return {"message": "停止请求已发送，请等待停止完成！"}
    else:
        raise HTTPException(status_code=500, detail="停止执行失败")

@router.get("/{set_id}/cases", response_model=dict)
async def get_execution_set_cases(
    set_id: int,
    case_code: Optional[str] = Query(None, description="用例编号"),
    case_name: Optional[str] = Query(None, description="用例名称"),
    priority: Optional[str] = Query(None, description="优先级"),
    execution_result: Optional[str] = Query(None, description="执行结果"),
    page: int = Query(1, ge=1, description="页码"),
    page_size: int = Query(20, ge=1, le=100, description="每页大小"),
    db: AsyncSession = Depends(get_db)
):
    """获取执行集中的用例列表"""
    from models.test_case import IVRTestCase
    from models.execution import CaseExecutionHistory, ExecutionResult

    # 检查执行集是否存在
    set_stmt = select(ExecutionSet).where(ExecutionSet.id == set_id)
    set_result = await db.execute(set_stmt)
    execution_set = set_result.scalar_one_or_none()

    if not execution_set:
        raise HTTPException(status_code=404, detail="执行集不存在")

    # 构建查询条件
    conditions = [ExecutionSetCase.set_id == set_id]

    if case_code:
        conditions.append(IVRTestCase.case_code == case_code)
    if case_name:
        conditions.append(IVRTestCase.case_name.like(f"%{case_name}%"))
    if priority:
        conditions.append(IVRTestCase.priority == priority)

    # 基础查询：执行集用例关联表 JOIN 用例表
    base_stmt = (
        select(ExecutionSetCase, IVRTestCase)
        .join(IVRTestCase, ExecutionSetCase.case_id == IVRTestCase.id)
        .where(and_(*conditions))
    )

    # 获取总数
    count_stmt = select(func.count(ExecutionSetCase.id)).join(IVRTestCase, ExecutionSetCase.case_id == IVRTestCase.id).where(and_(*conditions))
    count_result = await db.execute(count_stmt)
    total = count_result.scalar()

    # 获取分页数据
    stmt = (
        base_stmt
        .order_by(IVRTestCase.case_name.asc())
        .offset((page - 1) * page_size)
        .limit(page_size)
    )

    result = await db.execute(stmt)
    case_relations = result.all()

    # 获取每个用例的最新执行状态
    case_ids = [relation[0].case_id for relation in case_relations]

    # 查询最新执行历史
    latest_history_stmt = (
        select(CaseExecutionHistory)
        .where(
            and_(
                CaseExecutionHistory.set_id == set_id,
                CaseExecutionHistory.case_id.in_(case_ids)
            )
        )
        .order_by(CaseExecutionHistory.created_at.desc())
    )

    history_result = await db.execute(latest_history_stmt)
    all_histories = history_result.scalars().all()

    # 按case_id分组，获取每个用例的最新执行记录
    latest_histories = {}
    for history in all_histories:
        if history.case_id not in latest_histories:
            latest_histories[history.case_id] = history

    # 构建返回数据
    items = []
    for relation, test_case in case_relations:
        # 基本用例信息
        item = {
            'id': relation.id,
            'case_id': test_case.id,
            'case_code': test_case.case_code,
            'case_name': test_case.case_name,
            'priority': test_case.priority,
            'status': test_case.status,
            'precondition': test_case.precondition,
            'created_by': test_case.created_by,
            'updated_by': test_case.updated_by,
            'created_at': test_case.created_at.isoformat() if test_case.created_at else None,
            'updated_at': test_case.updated_at.isoformat() if test_case.updated_at else None,
        }

        # 执行状态信息
        latest_history = latest_histories.get(test_case.id)
        if latest_history:
            item.update({
                'latest_history_id': latest_history.id,
                'execution_result': ExecutionResult.get_name(latest_history.execution_result),
                'executed_by': latest_history.executor,
                'execution_duration': latest_history.execution_duration,
                'execution_start_time': latest_history.start_time.isoformat() if latest_history.start_time else None,
                'execution_end_time': latest_history.end_time.isoformat() if latest_history.end_time else None,
                'failure_reason': latest_history.failure_reason
            })
        else:
            # 没有执行历史的用例
            item.update({
                'latest_history_id': None,
                'execution_result': '未执行',
                'executed_by': None,
                'execution_duration': None,
                'execution_start_time': None,
                'execution_end_time': None,
                'failure_reason': None
            })

        # 执行结果过滤
        if execution_result and item['execution_result'] != execution_result:
            continue

        items.append(item)

    # 如果有执行结果过滤，需要重新计算总数和分页
    if execution_result:
        total = len(items)
        start_idx = (page - 1) * page_size
        end_idx = start_idx + page_size
        items = items[start_idx:end_idx]

    return {
        "items": items,
        "total": total,
        "page": page,
        "page_size": page_size
    }

@router.put("/{set_id}", response_model=dict)
async def update_execution_set(
    set_id: int,
    set_data: ExecutionSetUpdate,
    current_user: dict = Depends(lambda: {"sub": "admin"}),  # 临时处理
    db: AsyncSession = Depends(get_db)
):
    """更新执行集"""
    # 查询执行集
    stmt = select(ExecutionSet).where(ExecutionSet.id == set_id)
    result = await db.execute(stmt)
    execution_set = result.scalar_one_or_none()
    
    if not execution_set:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="执行集不存在"
        )
    
    # 更新执行集信息
    execution_set.set_name = set_data.set_name
    execution_set.remark = set_data.remark
    execution_set.updated_by = current_user["sub"]
    
    await db.commit()
    
    return {"message": "执行集更新成功"}

@router.delete("/{set_id}", response_model=dict)
async def delete_execution_set(
    set_id: int,
    current_user: dict = Depends(lambda: {"sub": "admin"}),  # 临时处理
    db: AsyncSession = Depends(get_db)
):
    """删除执行集"""
    # 查询执行集
    stmt = select(ExecutionSet).where(ExecutionSet.id == set_id)
    result = await db.execute(stmt)
    execution_set = result.scalar_one_or_none()

    if not execution_set:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="执行集不存在"
        )

    # 检查是否正在执行中
    if execution_set.status == ExecutionStatus.RUNNING:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="当前执行集正处于执行中，请稍后操作或停止执行后再操作！"
        )

    # 删除执行集（级联删除关联数据）
    await db.delete(execution_set)
    await db.commit()

    return {"message": "执行集删除成功"}

@router.post("/{set_id}/cases", response_model=dict)
async def add_cases_to_set(
    set_id: int,
    request: AddCasesRequest,
    current_user: dict = Depends(lambda: {"sub": "admin"}),  # 临时处理
    db: AsyncSession = Depends(get_db)
):
    """向执行集添加用例"""
    # 查询执行集
    stmt = select(ExecutionSet).where(ExecutionSet.id == set_id)
    result = await db.execute(stmt)
    execution_set = result.scalar_one_or_none()

    if not execution_set:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="执行集不存在"
        )

    # 验证用例是否存在且启用
    case_stmt = select(IVRTestCase).where(
        and_(
            IVRTestCase.id.in_(request.case_ids),
            IVRTestCase.status == "启用"
        )
    )
    case_result = await db.execute(case_stmt)
    valid_cases = case_result.scalars().all()

    if len(valid_cases) != len(request.case_ids):
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="部分用例不存在或未启用"
        )

    # 添加用例到执行集（避免重复）
    added_count = 0
    for case_id in request.case_ids:
        # 检查是否已存在
        existing_stmt = select(ExecutionSetCase).where(
            and_(
                ExecutionSetCase.set_id == set_id,
                ExecutionSetCase.case_id == case_id
            )
        )
        existing_result = await db.execute(existing_stmt)
        if existing_result.scalar_one_or_none():
            continue  # 已存在，跳过

        # 添加关联
        set_case = ExecutionSetCase(set_id=set_id, case_id=case_id)
        db.add(set_case)
        added_count += 1

    await db.commit()

    return {
        "message": f"成功添加 {added_count} 个用例到执行集",
        "added_count": added_count
    }

@router.get("/{set_id}/cases", response_model=dict)
async def get_execution_set_cases(
    set_id: int,
    page: int = Query(1, ge=1, description="页码"),
    page_size: int = Query(20, ge=1, le=100, description="每页大小"),
    db: AsyncSession = Depends(get_db)
):
    """获取执行集中的用例"""
    # 查询执行集
    set_stmt = select(ExecutionSet).where(ExecutionSet.id == set_id)
    set_result = await db.execute(set_stmt)
    execution_set = set_result.scalar_one_or_none()

    if not execution_set:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="执行集不存在"
        )

    # 查询执行集中的用例及其最新执行历史
    from models.test_case import IVRTestCase

    # 构建查询
    cases_stmt = (
        select(IVRTestCase, CaseExecutionHistory)
        .join(ExecutionSetCase, ExecutionSetCase.case_id == IVRTestCase.id)
        .outerjoin(
            CaseExecutionHistory,
            and_(
                CaseExecutionHistory.case_id == IVRTestCase.id,
                CaseExecutionHistory.set_id == set_id
            )
        )
        .where(ExecutionSetCase.set_id == set_id)
        .order_by(IVRTestCase.case_code)
        .offset((page - 1) * page_size)
        .limit(page_size)
    )

    result = await db.execute(cases_stmt)
    rows = result.fetchall()

    # 计算总数
    count_stmt = (
        select(func.count(IVRTestCase.id))
        .join(ExecutionSetCase, ExecutionSetCase.case_id == IVRTestCase.id)
        .where(ExecutionSetCase.set_id == set_id)
    )
    count_result = await db.execute(count_stmt)
    total = count_result.scalar()

    # 构建响应数据
    items = []
    for test_case, history in rows:
        case_dict = test_case.to_dict()

        # 添加执行历史信息
        if history:
            case_dict.update({
                "history_id": history.id,
                "execution_result": ExecutionResult.get_name(history.execution_result),
                "executor": history.executor,
                "execution_duration": history.execution_duration,
                "start_time": history.start_time.isoformat() if history.start_time else None,
                "end_time": history.end_time.isoformat() if history.end_time else None,
                "failure_reason": history.failure_reason,
                "case_snapshot": history.case_snapshot
            })
        else:
            case_dict.update({
                "history_id": None,
                "execution_result": None,
                "executor": None,
                "execution_duration": None,
                "start_time": None,
                "end_time": None,
                "failure_reason": None,
                "case_snapshot": None
            })

        items.append(case_dict)

    return {
        "items": items,
        "total": total,
        "page": page,
        "page_size": page_size
    }

@router.post("/{set_id}/execute", response_model=dict)
async def execute_cases(
    set_id: int,
    request: ExecuteCasesRequest,
    current_user: dict = Depends(lambda: {"sub": "admin"}),  # 临时处理
    db: AsyncSession = Depends(get_db)
):
    """执行用例"""

    # 查询执行集
    stmt = select(ExecutionSet).where(ExecutionSet.id == set_id)
    result = await db.execute(stmt)
    execution_set = result.scalar_one_or_none()

    if not execution_set:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="执行集不存在"
        )

    # 检查执行状态
    if execution_set.status == ExecutionStatus.RUNNING:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="执行集正在执行中"
        )

    # 获取要执行的用例
    if request.case_ids:
        # 执行指定用例
        case_ids = request.case_ids
    else:
        # 执行全部用例
        cases_stmt = select(ExecutionSetCase.case_id).where(ExecutionSetCase.set_id == set_id)
        cases_result = await db.execute(cases_stmt)
        case_ids = [row[0] for row in cases_result.fetchall()]

    if not case_ids:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="没有可执行的用例"
        )

    # 启动执行
    try:
        from services.execution_engine_v1 import execution_engine, ensure_execution_engine_running

        # 确保执行引擎正在运行
        ensure_execution_engine_running()

        # 开始执行
        success, err_msg = execution_engine.start_execution(set_id, case_ids, current_user["sub"])

        if success:
            return {
                "message": f"开始执行 {len(case_ids)} 个用例",
                "case_count": len(case_ids)
            }
        else:
            raise HTTPException(
                status_code=status.HTTP_421_MISDIRECTED_REQUEST,
                detail=err_msg
            )
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"{str(e)}"
        )




@router.get("/{set_id}/cases/{case_id}/execution-history")
async def get_case_execution_history(
    set_id: int,
    case_id: int,
    db: AsyncSession = Depends(get_db)
):
    """获取用例的所有执行历史"""
    try:
        # 获取用例基本信息
        case_stmt = select(IVRTestCase).where(IVRTestCase.id == case_id)
        case_result = await db.execute(case_stmt)
        test_case = case_result.scalar_one_or_none()

        if not test_case:
            raise HTTPException(status_code=404, detail="用例不存在")

        # 获取所有执行历史，按时间倒序
        history_stmt = (
            select(CaseExecutionHistory)
            .where(and_(
                CaseExecutionHistory.set_id == set_id,
                CaseExecutionHistory.case_id == case_id
            ))
            .order_by(CaseExecutionHistory.created_at.desc())
        )
        history_result = await db.execute(history_stmt)
        histories = history_result.scalars().all()

        # 构建返回数据
        return {
            "case_info": {
                "id": test_case.id,
                "case_code": test_case.case_code,
                "case_name": test_case.case_name,
                "priority": test_case.priority,
                "status": test_case.status,
                "precondition": test_case.precondition,
                "created_by": test_case.created_by,
                "updated_by": test_case.updated_by,
                "created_at": test_case.created_at.isoformat() if test_case.created_at else None,
                "updated_at": test_case.updated_at.isoformat() if test_case.updated_at else None
            },
            "execution_histories": [
                {
                    "id": history.id,
                    "execution_result": history.execution_result,
                    "execution_result_name": ExecutionResult.get_name(history.execution_result),
                    "executor": history.executor,
                    "execution_duration": history.execution_duration,
                    "start_time": history.start_time.isoformat() if history.start_time else None,
                    "end_time": history.end_time.isoformat() if history.end_time else None,
                    "failure_reason": history.failure_reason,
                    "created_at": history.created_at.isoformat() if history.created_at else None
                }
                for idx, history in enumerate(histories)
            ]
        }

    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"获取用例执行历史失败: {e}")
        raise HTTPException(status_code=500, detail=f"获取用例执行历史失败: {str(e)}")


@router.get("/{set_id}/cases/{case_id}/execution-details/{history_id}")
async def get_execution_details(
    set_id: int,
    case_id: int,
    history_id: int,
    db: AsyncSession = Depends(get_db)
):
    """获取执行历史详情"""
    try:
        # 获取执行历史记录
        history_stmt = (
            select(CaseExecutionHistory)
            .where(CaseExecutionHistory.id == history_id)
        )
        history_result = await db.execute(history_stmt)
        history = history_result.scalar_one_or_none()

        if not history:
            raise HTTPException(status_code=404, detail="执行历史记录不存在")

        # 获取步骤执行结果
        steps_stmt = (
            select(StepExecutionResult)
            .where(StepExecutionResult.history_id == history_id)
            .order_by(StepExecutionResult.step_order)
        )
        steps_result = await db.execute(steps_stmt)
        steps = steps_result.scalars().all()

        # 构建返回数据
        return {
            "history": {
                "id": history.id,
                "set_id": history.set_id,
                "case_id": history.case_id,
                "execution_result": history.execution_result,
                "execution_result_name": ExecutionResult.get_name(history.execution_result),
                "executor": history.executor,
                "execution_duration": history.execution_duration,
                "start_time": history.start_time.isoformat() if history.start_time else None,
                "end_time": history.end_time.isoformat() if history.end_time else None,
                "failure_reason": history.failure_reason,
                "case_snapshot": history.case_snapshot,
                "created_at": history.created_at.isoformat() if history.created_at else None
            },
            "steps": [
                {
                    "id": step.id,
                    "step_order": step.step_order,
                    "step_result": step.step_result,
                    "step_result_name": "成功" if step.step_result == 1 else "失败",
                    "actual_result": step.actual_result,
                    "oss_file_path": step.oss_file_path,
                    "created_at": step.created_at.isoformat() if step.created_at else None
                }
                for step in steps
            ]
        }

    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"获取执行详情失败: {e}")
        raise HTTPException(status_code=500, detail=f"获取执行详情失败: {str(e)}")


@router.delete("/{set_id}/cases/{case_id}")
async def remove_case_from_set(
    set_id: int,
    case_id: int,
    db: AsyncSession = Depends(get_db)
):
    """从执行集中删除用例"""
    try:
        # 检查执行集是否存在
        exec_set = await db.get(ExecutionSet, set_id)
        if not exec_set:
            raise HTTPException(status_code=404, detail="执行集不存在")

        # 检查执行集状态
        if exec_set.status in [1, 2]:  # 1: 执行中, 2: 停止中
            status_name = {0: "已停止", 1: "执行中", 2: "停止中"}.get(exec_set.status, "未知")
            raise HTTPException(status_code=400, detail=f"执行集状态为'{status_name}'，无法删除用例")

        # 查找执行集用例关联记录
        case_stmt = select(ExecutionSetCase).where(
            and_(
                ExecutionSetCase.set_id == set_id,
                ExecutionSetCase.case_id == case_id
            )
        )
        case_result = await db.execute(case_stmt)
        case_record = case_result.scalar_one_or_none()

        if not case_record:
            raise HTTPException(status_code=404, detail="用例不在此执行集中")

        # 删除关联记录
        await db.delete(case_record)
        await db.commit()

        return {"message": "用例删除成功"}

    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"删除用例失败: {e}")
        await db.rollback()
        raise HTTPException(status_code=500, detail=f"删除用例失败: {str(e)}")
