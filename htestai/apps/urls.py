from django.urls import path, include
from rest_framework.routers import DefaultRouter

from apps.views import chat_aiassistant_view, chat_generate_testcase_view, \
    chat_conversation_session_view, \
    chat_conversation_message_view, \
    chat_conversation_attachment_view, wiki_page_view, image_ocr_view, \
    task_management_execution_view, task_management_view, task_execution_log_view, \
    common_config_view, task_requirement_analysis_view, \
    task_requirement_highlight_risk_view, task_requirement_score_detail_view, test, \
    celery_monitor_view
from apps.views.oss2_view import (
    download_file, 
    upload_file, 
    delete_file, 
    list_files, 
    check_file_exists
)

router = DefaultRouter()
router.register(r'chat/conversation-sessions', chat_conversation_session_view.ChatConversationSessionViewSet)
router.register(r'chat/conversation-messages', chat_conversation_message_view.ChatConversationMessageViewSet)
router.register(r'chat/conversation-attachments', chat_conversation_attachment_view.ChatConversationAttachmentViewSet)

# 任务管理相关接口
router.register(r'task/management', task_management_view.TaskManagementViewSet)
router.register(r'task/execution-log', task_execution_log_view.TaskExecutionLogViewSet)
router.register(r'task/requirement-analysis', task_requirement_analysis_view.TaskRequirementAnalysisViewSet)
router.register(r'task/requirement-highlight-risk', task_requirement_highlight_risk_view.TaskRequirementHighlightRiskViewSet)
router.register(r'task/requirement-score-detail', task_requirement_score_detail_view.TaskRequirementScoreDetailViewSet)

# 通用配置接口
router.register(r'common/config', common_config_view.CommonConfigViewSet)

urlpatterns = [
    path('', include(router.urls)),
    path('chat/testcase-generate-agent/', chat_generate_testcase_view.test_case_graph_agent_generate),
    path('chat/user-conversations/', chat_aiassistant_view.user_conversation_with_messages),
    path('chat/user-attachment-upload/',
         chat_conversation_attachment_view.ChatConversationAttachmentUploadView.as_view(), name='file-batch-upload'),
    path('chat/test/assistant/graph', chat_aiassistant_view.test_assistant_graph_stream,
         name='test_assistant_graph_stream'),

    path('task/page/parse', wiki_page_view.parse_wiki_page_to_md, name="parse_wiki_page_to_md"),
    path('task/page/exist', wiki_page_view.wiki_page_exists, name="wiki_page_exists"),
    path('task/page/children', wiki_page_view.wiki_page_children, name="wiki_page_children"),
    path('task/images/conversion', wiki_page_view.process_wiki_images_to_base64, name="process_wiki_images_to_base64"),
    path('task/page/splicing', wiki_page_view.wiki_page_and_image_splicing, name="wiki_page_and_image_splicing"),
    path('task/markdown/split', wiki_page_view.split_and_merge_markdown, name="split_and_merge_markdown"),
    path('wiki-meta/<path:full_path>', wiki_page_view.proxy_to_confluence, name="proxy_to_confluence"),
    path('task/image/ocr', image_ocr_view.images_base64_to_text, name="images_base64_to_text"),
    path('task/execution', task_management_execution_view.task_single_execution, name="task_single_execution"),

    path('test/task/execution', test.test_execution, name="test_execution"),
    
    # Celery 监控接口
    path('celery/worker/status', celery_monitor_view.celery_worker_status, name="celery_worker_status"),
    path('celery/task/status', celery_monitor_view.celery_task_status, name="celery_task_status"),
    
    # OSS文件操作API
    path("oss/download", download_file, name="oss_download_file"),
    path("oss/upload", upload_file, name="oss_upload_file"),
    path("oss/delete", delete_file, name="oss_delete_file"),
    path("oss/list", list_files, name="oss_list_files"),
    path("oss/check", check_file_exists, name="oss_check_file_exists"),
]
