from django.apps import AppConfig
import logging

logging.basicConfig(level=logging.INFO, format='%(asctime)s - %(name)s - %(levelname)s - %(message)s')
logger = logging.getLogger(__name__)


class AppsConfig(AppConfig):
    """
    Django 应用配置类
    """
    default_auto_field = 'django.db.models.BigAutoField'
    name = 'apps'

    # 全局变量，用于存储初始化后的对象
    llm = None
    graph = None

    def ready(self):
        # 应用启动时的初始化 避免重复初始化
        if not hasattr(self, '_initialized'):
            self._initialize_app()
            self._initialized = True

    def _initialize_app(self):
        """应用初始化逻辑"""
        try:
            logger.info("应用启动，执行初始化...")

            # 初始化LLM和Graph
            from utils.llm_utils import get_llm
            from apps.core.graph.chatbox_graph import create_graph

            llm = get_llm("qwen")
            graph = create_graph(llm)

            # 保存到应用配置实例中
            self.llm = llm
            self.graph = graph

            # 初始化服务
            # ChatService.initialize(llm, graph)

            logger.info("应用初始化完成")

        except Exception as e:
            logger.error(f"应用初始化过程中出错: {str(e)}")
            raise

    def __del__(self):
        """应用关闭时的清理"""
        logger.info("应用关闭，执行清理...")
        # 清理资源
        if hasattr(self, 'graph') and self.graph:
            # 清理Graph相关资源
            pass
        if hasattr(self, 'llm') and self.llm:
            # 清理LLM相关资源
            pass
