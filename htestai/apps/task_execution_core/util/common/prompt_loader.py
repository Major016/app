"""
提示词加载器模块

提供统一的提示词加载功能，支持从数据库或默认配置加载提示词。
优先从数据库加载，如果数据库中不存在则使用默认提示词。
"""

from typing import Optional
from apps.models.common_config_model import CommonConfig
from apps.task_execution_core.constant.prompt_templates import (
    OCRPrompts,
    RequirementAnalysisPrompts,
    RuleExtractionPrompts,
    TestCaseGenerationPrompts
)
from utils.logger_utils import get_logger

logger = get_logger('task_execution_core')


class PromptLoader:
    """
    提示词加载器
    
    统一管理提示词的加载逻辑，优先从数据库加载，如果不存在则使用默认值。
    支持缓存机制，减少数据库访问。
    
    使用方式：
    ```python
    # 基础用法 - 加载OCR提示词
    loader = PromptLoader()
    system_prompt = loader.get_ocr_system_prompt()
    user_prompt = loader.get_ocr_user_prompt()
    
    # 强制刷新缓存
    loader = PromptLoader(use_cache=False)
    
    # 或者清除缓存后重新加载
    loader.clear_cache()
    system_prompt = loader.get_ocr_system_prompt()
    ```
    """
    
    # 类级别的缓存
    _cache = {}
    
    def __init__(self, use_cache: bool = True):
        """
        初始化提示词加载器
        
        Args:
            use_cache: 是否使用缓存，默认True
        """
        self.use_cache = use_cache
    
    def get_ocr_system_prompt(self) -> str:
        """
        获取OCR系统提示词
        
        优先从数据库加载，如果不存在则返回默认提示词。
        
        Returns:
            str: OCR系统提示词
        """
        return self._load_prompt(
            config_key=OCRPrompts.DB_CONFIG_KEY,
            default_prompt=OCRPrompts.SYSTEM_PROMPT,
            prompt_name="OCR系统提示词"
        )
    
    def get_ocr_user_prompt(self) -> str:
        """
        获取OCR用户提示词
        
        Returns:
            str: OCR用户提示词
        """
        return OCRPrompts.USER_PROMPT
    
    def get_requirement_analysis_prompt(self) -> str:
        """
        获取需求分析提示词
        
        优先从数据库加载，如果不存在则返回默认提示词。
        
        Returns:
            str: 需求分析提示词
        """
        return self._load_prompt(
            config_key=RequirementAnalysisPrompts.DB_CONFIG_KEY,
            default_prompt=RequirementAnalysisPrompts.SYSTEM_PROMPT,
            prompt_name="需求分析提示词"
        )
    
    def get_rule_extraction_prompt(self) -> str:
        """
        获取规则提取提示词
        
        优先从数据库加载，如果不存在则返回默认提示词。
        
        Returns:
            str: 规则提取提示词
        """
        return self._load_prompt(
            config_key=RuleExtractionPrompts.DB_CONFIG_KEY,
            default_prompt=RuleExtractionPrompts.SYSTEM_PROMPT,
            prompt_name="规则提取提示词"
        )
    
    def get_test_case_generation_prompt(self) -> str:
        """
        获取用例生成提示词
        
        优先从数据库加载，如果不存在则返回默认提示词。
        
        Returns:
            str: 用例生成提示词
        """
        return self._load_prompt(
            config_key=TestCaseGenerationPrompts.DB_CONFIG_KEY,
            default_prompt=TestCaseGenerationPrompts.SYSTEM_PROMPT,
            prompt_name="用例生成提示词"
        )
    
    def _load_prompt(
        self,
        config_key: str,
        default_prompt: str,
        prompt_name: str
    ) -> str:
        """
        从数据库或默认配置加载提示词（内部方法）
        
        Args:
            config_key: 数据库配置键名
            default_prompt: 默认提示词
            prompt_name: 提示词名称（用于日志）
            
        Returns:
            str: 提示词内容
        """
        # 检查缓存
        if self.use_cache and config_key in self._cache:
            logger.debug(f"从缓存加载{prompt_name}: {config_key}")
            return self._cache[config_key]
        
        # 尝试从数据库加载
        try:
            config = CommonConfig.objects.filter(
                config_key=config_key,
                is_enabled=1,
                is_del=0
            ).first()
            
            if config and config.config_value:
                prompt = config.config_value.strip()
                logger.info(f"成功从数据库加载{prompt_name}")
                
                # 更新缓存
                if self.use_cache:
                    self._cache[config_key] = prompt
                
                return prompt
            else:
                logger.warning(f"数据库中未找到{prompt_name}配置，使用默认值")
                
                # 缓存默认值
                if self.use_cache:
                    self._cache[config_key] = default_prompt
                
                return default_prompt
                
        except Exception as e:
            logger.error(f"获取{prompt_name}失败: {str(e)}，使用默认值")
            
            # 缓存默认值
            if self.use_cache:
                self._cache[config_key] = default_prompt
            
            return default_prompt
    
    @classmethod
    def clear_cache(cls) -> None:
        """
        清除提示词缓存
        
        当数据库中的提示词配置更新后，需要调用此方法清除缓存。
        """
        cls._cache.clear()
        logger.info("提示词缓存已清除")
    
    @classmethod
    def refresh_prompt(cls, config_key: str) -> None:
        """
        刷新指定的提示词缓存
        
        Args:
            config_key: 配置键名
        """
        if config_key in cls._cache:
            del cls._cache[config_key]
            logger.info(f"提示词缓存已刷新: {config_key}")


# 提供便捷的函数接口
def get_ocr_system_prompt() -> str:
    """
    获取OCR系统提示词（便捷函数）
    
    Returns:
        str: OCR系统提示词
    """
    loader = PromptLoader()
    return loader.get_ocr_system_prompt()


def get_ocr_user_prompt() -> str:
    """
    获取OCR用户提示词（便捷函数）
    
    Returns:
        str: OCR用户提示词
    """
    loader = PromptLoader()
    return loader.get_ocr_user_prompt()


def clear_prompt_cache() -> None:
    """
    清除提示词缓存（便捷函数）
    """
    PromptLoader.clear_cache()

