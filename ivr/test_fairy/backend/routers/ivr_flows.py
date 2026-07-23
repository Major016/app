"""
IVR流程管理路由
"""

from fastapi import APIRouter, HTTPException, status
from sqlalchemy import create_engine, text
from pydantic import BaseModel
from typing import List, Dict, Any, Union
import json
import logging

from config.settings import settings

logger = logging.getLogger(__name__)

router = APIRouter()


class IVRFlowResponse(BaseModel):
    """IVR流程响应模型"""
    flow_key: str
    flow_name: str
    version: int


class RawInfoResponse(BaseModel):
    """Raw Info响应模型"""
    raw_info: str
    called_number_list: List[str]


class GenerateTestCasesRequest(BaseModel):
    """生成测试用例请求模型"""
    flow_key: str
    raw_info: Dict[str, Any]
    sub_flow_list: List[str]
    caller_number: str  # 主叫号码
    callee_number: str  # 被叫号码


class TestCaseStep(BaseModel):
    """测试步骤模型"""
    step_order: int
    action: Union[int, str]  # 支持整数和字符串类型
    value: str
    wait_duration: int
    expected_value: str


class GeneratedTestCase(BaseModel):
    """生成的测试用例模型"""
    name: str
    description: str
    steps: List[TestCaseStep]


def get_ivr_db_engine():
    """获取IVR数据库引擎"""
    try:
        return create_engine(settings.ivr_database_url)
    except Exception as e:
        logger.error(f"创建IVR数据库引擎失败: {e}")
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail="数据库连接失败"
        )


@router.get("/running", response_model=List[IVRFlowResponse])
async def get_running_flows():
    """获取所有正在运行的主流程"""
    try:
        engine = get_ivr_db_engine()
        
        query = text("""
            SELECT tenant, flow_key, flow_name, last_version 
            FROM ivr_flows 
            WHERE type='MAIN' AND status='RUNNING' AND deleted_flag=0
        """)
        
        with engine.connect() as connection:
            results = connection.execute(query).fetchall()
            
        flows = []
        for row in results:
            flows.append(IVRFlowResponse(
                flow_key=row[1],
                flow_name=row[2],
                version=row[3]
            ))
        
        logger.info(f"获取到 {len(flows)} 个运行中的主流程")
        return flows
        
    except Exception as e:
        logger.error(f"获取运行中的流程失败: {e}")
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"获取流程列表失败: {str(e)}"
        )


@router.get("/{flow_key}/{version}/raw-info", response_model=RawInfoResponse)
async def get_flow_raw_info(flow_key: str, version: int):
    """获取指定流程版本的raw_info和被叫号码列表"""
    try:
        engine = get_ivr_db_engine()

        # 查询流程的raw_info
        query_raw_info = text("""
            SELECT raw_info
            FROM ivr_flow_version
            WHERE flow_key = :flow_key
              AND version = :version
              AND status = 'RUNNING'
              AND deleted_flag = 0
        """)

        # 查询被叫号码列表
        query_called_numbers = text("""
            SELECT called_number
            FROM ivr_called_relations
            WHERE deleted_flag = 0
              AND flow_key = :flow_key
        """)

        with engine.connect() as connection:
            # 获取raw_info
            raw_info_result = connection.execute(query_raw_info, {
                "flow_key": flow_key,
                "version": version
            }).fetchone()

            if not raw_info_result:
                raise HTTPException(
                    status_code=status.HTTP_404_NOT_FOUND,
                    detail=f"未找到流程 {flow_key} 版本 {version} 的信息"
                )

            # 获取被叫号码列表
            called_numbers_result = connection.execute(query_called_numbers, {
                "flow_key": flow_key
            }).fetchall()

            called_number_list = [row[0] for row in called_numbers_result] if called_numbers_result else []

        logger.info(f"成功获取流程 {flow_key} v{version} 的raw_info和 {len(called_number_list)} 个被叫号码")
        return RawInfoResponse(
            raw_info=raw_info_result[0],
            called_number_list=called_number_list
        )

    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"获取流程raw_info失败: {e}")
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"获取流程信息失败: {str(e)}"
        )


def extract_sub_flow_keys(raw_info_str: str) -> List[str]:
    """从raw_info中提取子流程keys"""
    try:
        if isinstance(raw_info_str, str):
            raw_info = json.loads(raw_info_str)
        else:
            raw_info = raw_info_str
        
        sub_flow_keys = set()
        
        for node in raw_info.get('nodes', []):
            node_data = node.get('data', {})
            if node_data.get('moduleType') == 'sub_flow':
                function_obj = node_data.get('functionObj')
                if function_obj:
                    sub_flow_keys.add(function_obj)
        
        return list(sub_flow_keys)
        
    except Exception as e:
        logger.error(f"提取子流程keys失败: {e}")
        return []


@router.post("/generate-from-flow", response_model=List[GeneratedTestCase])
async def generate_test_cases_from_flow(request: GenerateTestCasesRequest):
    """从IVR流程生成测试用例"""
    try:
        from services.ivr_test_case_gen_service import IvrTestCaseGenService
        
        # 创建服务实例
        service = IvrTestCaseGenService()
        
        # 生成测试用例
        test_cases = await service.generate_cases_from_flow(
            flow_key=request.flow_key,
            raw_info=request.raw_info,
            sub_flow_list=request.sub_flow_list,
            caller_number=request.caller_number,
            callee_number=request.callee_number
        )
        
        # 转换为响应格式
        result = []
        for case in test_cases:
            steps = []
            for step in case.get('steps', []):
                steps.append(TestCaseStep(
                    step_order=step['step_order'],
                    action=step['action'],
                    value=step['value'],
                    wait_duration=step['wait_duration'],
                    expected_value=step['expected_value']
                ))
            
            result.append(GeneratedTestCase(
                name=case['name'],
                description=case['description'],
                steps=steps
            ))
        
        logger.info(f"成功生成 {len(result)} 个测试用例")
        return result
        
    except Exception as e:
        logger.error(f"生成测试用例失败: {e}")
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"生成测试用例失败: {str(e)}"
        )
