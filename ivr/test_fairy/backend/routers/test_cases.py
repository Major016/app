"""
测试用例管理路由
"""

from fastapi import APIRouter, Depends, HTTPException, status, Query
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select, func, and_, delete
from sqlalchemy.orm import selectinload
from pydantic import BaseModel, validator
from typing import Optional, List, Union
from datetime import datetime
import uuid

from config.database import get_db
from models.test_case import IVRTestCase, IVRTestStep, Priority, CaseStatus, StepAction

router = APIRouter()

class TestStepCreate(BaseModel):
    """测试步骤创建"""
    step_order: int
    action: Union[int, str]  # 支持整数和字符串类型
    value: Optional[str] = None
    expected_value: Optional[str] = None
    wait_duration: Optional[int] = 5

    @validator('value')
    def validate_value(cls, v, values):
        action = values.get('action')
        # 转换动作为统一格式进行验证
        action_text = cls._get_action_text(action)
        if action_text in ["拨号", "按键"]:
            if not v or v.strip() == '':
                raise ValueError(f'{action_text}动作需要填写值字段')
        elif action_text == "挂断":
            return None
        return v

    @validator('expected_value')
    def validate_expected_value(cls, v, values):
        action = values.get('action')
        action_text = cls._get_action_text(action)
        if action_text == "挂断":
            return None
        return v

    @validator('action')
    def validate_action(cls, v):
        # 支持整数和字符串两种格式
        if isinstance(v, int):
            if v not in [0, 1, 2]:
                raise ValueError('动作只能是：0(拨号)、1(按键)、2(挂断)')
        elif isinstance(v, str):
            if v not in ["拨号", "按键", "挂断"]:
                raise ValueError('动作只能是：拨号、按键、挂断')
        else:
            raise ValueError('动作类型不正确')
        return v

    @staticmethod
    def _get_action_text(action):
        """将动作转换为文本格式"""
        if isinstance(action, int):
            action_map = {0: "拨号", 1: "按键", 2: "挂断"}
            return action_map.get(action, "未知")
        return action

class TestCaseCreate(BaseModel):
    """测试用例创建"""
    case_name: str
    priority: str = "P0"
    status: str = "启用"
    precondition: Optional[str] = None
    steps: List[TestStepCreate]
    
    @validator('case_name')
    def validate_case_name(cls, v):
        if len(v) > 200:
            raise ValueError('用例名称长度不能超过200个字符')
        return v

class TestCaseUpdate(BaseModel):
    """测试用例更新"""
    case_name: str
    priority: str
    status: str
    precondition: Optional[str] = None
    steps: List[TestStepCreate]
    
    @validator('case_name')
    def validate_case_name(cls, v):
        if len(v) > 200:
            raise ValueError('用例名称长度不能超过200个字符')
        return v

class TestStepResponse(BaseModel):
    """测试步骤响应"""
    id: int
    step_order: int
    action: str
    value: Optional[str]
    expected_value: Optional[str]
    wait_duration: Optional[int]

class TestCaseResponse(BaseModel):
    """测试用例响应"""
    id: int
    case_code: str
    case_name: str
    priority: str
    status: str
    precondition: Optional[str]
    created_by: str
    updated_by: str
    created_at: str
    updated_at: str
    steps: List[TestStepResponse]

class TestCaseListResponse(BaseModel):
    """测试用例列表响应"""
    items: List[TestCaseResponse]
    total: int
    page: int
    page_size: int

async def generate_case_code(db: AsyncSession) -> str:
    """生成用例编号 - TCxxxxxx格式"""
    # 查询所有TC开头的用例编号，然后在Python中过滤
    stmt = select(IVRTestCase.case_code).where(
        IVRTestCase.case_code.like('TC%')
    ).order_by(IVRTestCase.case_code.desc())
    result = await db.execute(stmt)
    all_codes = result.scalars().all()

    # 过滤出符合TCxxxxxx格式的编号
    valid_codes = []
    for code in all_codes:
        if code and len(code) == 8 and code.startswith('TC') and code[2:].isdigit():
            valid_codes.append(code)

    if valid_codes:
        # 找到最大的数字
        max_number = 0
        for code in valid_codes:
            try:
                number = int(code[2:])
                if number > max_number:
                    max_number = number
            except ValueError:
                continue
        next_number = max_number + 1
    else:
        next_number = 1

    # 格式化为6位数字，前补零
    return f"TC{next_number:06d}"

def convert_priority_to_int(priority_str: str) -> int:
    """转换优先级字符串为数字"""
    return {"P0": Priority.P0, "P1": Priority.P1, "P2": Priority.P2}.get(priority_str, Priority.P0)

def convert_status_to_int(status_str: str) -> int:
    """转换状态字符串为数字"""
    return CaseStatus.ENABLED if status_str == "启用" else CaseStatus.DISABLED

def convert_action_to_int(action_str: str) -> int:
    """转换动作字符串为数字"""
    return {"拨号": StepAction.DIAL, "按键": StepAction.PRESS, "挂断": StepAction.HANGUP}.get(action_str, StepAction.DIAL)

@router.get("/", response_model=TestCaseListResponse)
async def get_test_cases(
    case_code: Optional[str] = Query(None, description="用例编号精确查询"),
    case_name: Optional[str] = Query(None, description="用例名称模糊查询"),
    priority: Optional[str] = Query(None, description="优先级"),
    status: Optional[str] = Query(None, description="状态"),
    created_by: Optional[str] = Query(None, description="创建人模糊查询"),
    updated_by: Optional[str] = Query(None, description="更新人模糊查询"),
    page: int = Query(1, ge=1, description="页码"),
    page_size: int = Query(20, ge=1, le=100, description="每页大小"),
    sort_by: str = Query("updated_at", description="排序字段"),
    sort_order: str = Query("desc", description="排序方向"),
    db: AsyncSession = Depends(get_db)
):
    """查询测试用例列表"""
    # 构建查询条件
    conditions = []
    if case_code:
        conditions.append(IVRTestCase.case_code == case_code)
    if case_name:
        conditions.append(IVRTestCase.case_name.like(f"%{case_name}%"))
    if priority:
        priority_value = {"P0": Priority.P0, "P1": Priority.P1, "P2": Priority.P2}.get(priority)
        if priority_value is not None:
            conditions.append(IVRTestCase.priority == priority_value)
    if status:
        status_value = CaseStatus.ENABLED if status == "启用" else CaseStatus.DISABLED
        conditions.append(IVRTestCase.status == status_value)
    if created_by:
        conditions.append(IVRTestCase.created_by.like(f"%{created_by}%"))
    if updated_by:
        conditions.append(IVRTestCase.updated_by.like(f"%{updated_by}%"))
    
    # 查询总数
    count_stmt = select(func.count(IVRTestCase.id))
    if conditions:
        count_stmt = count_stmt.where(and_(*conditions))
    
    count_result = await db.execute(count_stmt)
    total = count_result.scalar()
    
    # 构建排序
    order_column = getattr(IVRTestCase, sort_by, IVRTestCase.updated_at)
    if sort_order.lower() == "asc":
        order_clause = order_column.asc()
    else:
        order_clause = order_column.desc()
    
    # 查询数据
    stmt = select(IVRTestCase).options(selectinload(IVRTestCase.steps)).order_by(order_clause)
    if conditions:
        stmt = stmt.where(and_(*conditions))
    
    stmt = stmt.offset((page - 1) * page_size).limit(page_size)
    result = await db.execute(stmt)
    test_cases = result.scalars().all()
    
    return TestCaseListResponse(
        items=[
            TestCaseResponse(
                id=case.id,
                case_code=case.case_code,
                case_name=case.case_name,
                priority=Priority.get_name(case.priority),
                status=CaseStatus.get_name(case.status),
                precondition=case.precondition,
                created_by=case.created_by,
                updated_by=case.updated_by,
                created_at=case.created_at.isoformat(),
                updated_at=case.updated_at.isoformat(),
                steps=[
                    TestStepResponse(
                        id=step.id,
                        step_order=step.step_order,
                        action=StepAction.get_name(step.action),
                        value=step.value,
                        expected_value=step.expected_value,
                        wait_duration=step.wait_duration
                    ) for step in sorted(case.steps, key=lambda x: x.step_order)
                ]
            ) for case in test_cases
        ],
        total=total,
        page=page,
        page_size=page_size
    )

@router.post("/", response_model=TestCaseResponse)
async def create_test_case(
    case_data: TestCaseCreate,
    current_user: dict = Depends(lambda: {"sub": "admin"}),  # 临时处理
    db: AsyncSession = Depends(get_db)
):
    """创建测试用例"""
    # 生成用例编号
    case_code = await generate_case_code(db)

    # 转换优先级和状态
    priority_value = {"P0": Priority.P0, "P1": Priority.P1, "P2": Priority.P2}.get(case_data.priority, Priority.P0)
    status_value = CaseStatus.ENABLED if case_data.status == "启用" else CaseStatus.DISABLED

    # 创建测试用例
    new_case = IVRTestCase(
        case_code=case_code,
        case_name=case_data.case_name,
        priority=priority_value,
        status=status_value,
        precondition=case_data.precondition,
        created_by=current_user["sub"],
        updated_by=current_user["sub"]
    )
    
    db.add(new_case)
    await db.flush()  # 获取ID
    
    # 创建测试步骤
    for step_data in case_data.steps:
        # 转换动作 - 优先处理整数类型
        if isinstance(step_data.action, int):
            action_value = step_data.action
        elif isinstance(step_data.action, str):
            if step_data.action in ["0", "1", "2"]:
                action_value = int(step_data.action)
            else:
                action_value = {"拨号": StepAction.DIAL, "按键": StepAction.PRESS, "挂断": StepAction.HANGUP}.get(step_data.action, StepAction.DIAL)
        else:
            action_value = StepAction.DIAL

        new_step = IVRTestStep(
            case_id=new_case.id,
            step_order=step_data.step_order,
            action=action_value,
            value=step_data.value,
            expected_value=step_data.expected_value,
            wait_duration=step_data.wait_duration,
            created_by=current_user["sub"],
            updated_by=current_user["sub"]
        )
        db.add(new_step)
    
    await db.commit()

    # 刷新对象以获取最新数据
    await db.refresh(new_case)

    # 重新查询以获取完整的用例数据（包括步骤）
    stmt = select(IVRTestCase).options(selectinload(IVRTestCase.steps)).where(IVRTestCase.id == new_case.id)
    result = await db.execute(stmt)
    created_case = result.scalar_one()

    return TestCaseResponse(
        id=created_case.id,
        case_code=created_case.case_code,
        case_name=created_case.case_name,
        priority=Priority.get_name(created_case.priority),
        status=CaseStatus.get_name(created_case.status),
        precondition=created_case.precondition,
        created_by=created_case.created_by,
        updated_by=created_case.updated_by,
        created_at=created_case.created_at.isoformat(),
        updated_at=created_case.updated_at.isoformat(),
        steps=[
            TestStepResponse(
                id=step.id,
                step_order=step.step_order,
                action=StepAction.get_name(step.action),
                value=step.value,
                expected_value=step.expected_value,
                wait_duration=step.wait_duration
            ) for step in sorted(created_case.steps, key=lambda x: x.step_order)
        ]
    )

@router.get("/{case_id}", response_model=TestCaseResponse)
async def get_test_case(
    case_id: int,
    db: AsyncSession = Depends(get_db)
):
    """获取测试用例详情"""
    stmt = select(IVRTestCase).options(selectinload(IVRTestCase.steps)).where(IVRTestCase.id == case_id)
    result = await db.execute(stmt)
    test_case = result.scalar_one_or_none()

    if not test_case:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="测试用例不存在"
        )

    return TestCaseResponse(
        id=test_case.id,
        case_code=test_case.case_code,
        case_name=test_case.case_name,
        priority=Priority.get_name(test_case.priority),
        status=CaseStatus.get_name(test_case.status),
        precondition=test_case.precondition,
        created_by=test_case.created_by,
        updated_by=test_case.updated_by,
        created_at=test_case.created_at.isoformat(),
        updated_at=test_case.updated_at.isoformat(),
        steps=[
            TestStepResponse(
                id=step.id,
                step_order=step.step_order,
                action=StepAction.get_name(step.action),
                value=step.value,
                expected_value=step.expected_value,
                wait_duration=step.wait_duration
            ) for step in sorted(test_case.steps, key=lambda x: x.step_order)
        ]
    )

@router.put("/{case_id}", response_model=dict)
async def update_test_case(
    case_id: int,
    case_data: TestCaseUpdate,
    current_user: dict = Depends(lambda: {"sub": "admin"}),  # 临时处理
    db: AsyncSession = Depends(get_db)
):
    """更新测试用例"""
    # 查询测试用例
    stmt = select(IVRTestCase).options(selectinload(IVRTestCase.steps)).where(IVRTestCase.id == case_id)
    result = await db.execute(stmt)
    test_case = result.scalar_one_or_none()

    if not test_case:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="测试用例不存在"
        )

    # 更新基本信息
    test_case.case_name = case_data.case_name
    test_case.priority = convert_priority_to_int(case_data.priority)
    test_case.status = convert_status_to_int(case_data.status)
    test_case.precondition = case_data.precondition
    test_case.updated_by = current_user["sub"]

    # 删除原有步骤
    await db.execute(delete(IVRTestStep).where(IVRTestStep.case_id == case_id))

    # 创建新步骤
    for step_data in case_data.steps:
        new_step = IVRTestStep(
            case_id=case_id,
            step_order=step_data.step_order,
            action=convert_action_to_int(step_data.action),
            value=step_data.value,
            expected_value=step_data.expected_value,
            wait_duration=step_data.wait_duration,
            created_by=current_user["sub"],
            updated_by=current_user["sub"]
        )
        db.add(new_step)

    await db.commit()

    return {"message": "测试用例更新成功"}

@router.delete("/{case_id}", response_model=dict)
async def delete_test_case(
    case_id: int,
    current_user: dict = Depends(lambda: {"sub": "admin"}),  # 临时处理
    db: AsyncSession = Depends(get_db)
):
    """删除测试用例"""
    # 查询测试用例
    stmt = select(IVRTestCase).where(IVRTestCase.id == case_id)
    result = await db.execute(stmt)
    test_case = result.scalar_one_or_none()

    if not test_case:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="测试用例不存在"
        )

    # 删除测试用例（级联删除步骤）
    await db.delete(test_case)
    await db.commit()

    return {"message": "测试用例删除成功"}

@router.post("/batch", response_model=dict)
async def batch_create_test_cases(
    cases_data: List[TestCaseCreate],
    current_user: dict = Depends(lambda: {"sub": "admin"}),  # 临时处理
    db: AsyncSession = Depends(get_db)
):
    """批量创建测试用例"""
    try:
        created_cases = []

        for case_data in cases_data:
            # 生成用例编号
            case_code = await generate_case_code(db)

            # 转换优先级和状态
            priority_value = {"P0": Priority.P0, "P1": Priority.P1, "P2": Priority.P2}.get(case_data.priority, Priority.P0)
            status_value = CaseStatus.ENABLED if case_data.status == "启用" else CaseStatus.DISABLED

            # 创建测试用例
            new_case = IVRTestCase(
                case_code=case_code,
                case_name=case_data.case_name,
                priority=priority_value,
                status=status_value,
                precondition=case_data.precondition,
                created_by=current_user["sub"],
                updated_by=current_user["sub"]
            )

            db.add(new_case)
            await db.flush()  # 获取ID

            # 创建测试步骤
            for step_data in case_data.steps:
                # 转换动作 - 优先处理整数类型
                if isinstance(step_data.action, int):
                    action_value = step_data.action
                elif isinstance(step_data.action, str):
                    if step_data.action in ["0", "1", "2"]:
                        action_value = int(step_data.action)
                    else:
                        action_value = {"拨号": StepAction.DIAL, "按键": StepAction.PRESS, "挂断": StepAction.HANGUP}.get(step_data.action, StepAction.DIAL)
                else:
                    action_value = StepAction.DIAL

                new_step = IVRTestStep(
                    case_id=new_case.id,
                    step_order=step_data.step_order,
                    action=action_value,
                    value=step_data.value,
                    expected_value=step_data.expected_value,
                    wait_duration=step_data.wait_duration,
                    created_by=current_user["sub"],
                    updated_by=current_user["sub"]
                )
                db.add(new_step)

            created_cases.append(new_case.id)

        await db.commit()

        return {
            "message": f"成功批量创建 {len(created_cases)} 个测试用例",
            "created_count": len(created_cases),
            "case_ids": created_cases
        }

    except Exception as e:
        await db.rollback()
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"批量创建测试用例失败: {str(e)}"
        )

@router.get("/enabled/list", response_model=TestCaseListResponse)
async def get_enabled_test_cases(
    case_code: Optional[str] = Query(None, description="用例编号精确查询"),
    case_name: Optional[str] = Query(None, description="用例名称模糊查询"),
    priority: Optional[str] = Query(None, description="优先级"),
    page: int = Query(1, ge=1, description="页码"),
    page_size: int = Query(20, ge=1, le=100, description="每页大小"),
    db: AsyncSession = Depends(get_db)
):
    """获取启用状态的测试用例列表（用于执行集添加用例）"""
    # 构建查询条件
    conditions = [IVRTestCase.status == CaseStatus.ENABLED]
    if case_code:
        conditions.append(IVRTestCase.case_code == case_code)
    if case_name:
        conditions.append(IVRTestCase.case_name.like(f"%{case_name}%"))
    if priority:
        priority_value = convert_priority_to_int(priority)
        conditions.append(IVRTestCase.priority == priority_value)

    # 查询总数
    count_stmt = select(func.count(IVRTestCase.id)).where(and_(*conditions))
    count_result = await db.execute(count_stmt)
    total = count_result.scalar()

    # 查询数据
    stmt = select(IVRTestCase).where(and_(*conditions)).order_by(IVRTestCase.updated_at.desc())
    stmt = stmt.offset((page - 1) * page_size).limit(page_size)
    result = await db.execute(stmt)
    test_cases = result.scalars().all()

    return TestCaseListResponse(
        items=[
            TestCaseResponse(
                id=case.id,
                case_code=case.case_code,
                case_name=case.case_name,
                priority=Priority.get_name(case.priority),
                status=CaseStatus.get_name(case.status),
                precondition=case.precondition,
                created_by=case.created_by,
                updated_by=case.updated_by,
                created_at=case.created_at.isoformat(),
                updated_at=case.updated_at.isoformat(),
                steps=[]  # 简化响应，不包含步骤详情
            ) for case in test_cases
        ],
        total=total,
        page=page,
        page_size=page_size
    )
