"""
JSON日志格式化器
按照指定格式输出JSON格式的日志
"""
import json
import logging
import time
import threading
import socket
import os
from datetime import datetime


class JSONFormatter(logging.Formatter):
    """
    自定义JSON格式化器
    按照指定格式输出JSON格式的日志
    """
    
    def __init__(self):
        super().__init__()
        # 获取主机信息
        self.hostname = socket.gethostname()
        self.node_ip = self._get_node_ip()
        self.server_ip = self._get_server_ip()
        self.app_version = "1.0.0"  # 可以从环境变量或配置中获取
        self.context = "htestai"
        self.cluster_name = os.environ.get('CLUSTER_NAME', 'default')
        self.gray_lane = "main"
    
    def _get_node_ip(self):
        """获取节点IP"""
        try:
            # 获取本机IP地址
            return "127.0.0.1"
        except Exception:
            return "127.0.0.1"
    
    def _get_server_ip(self):
        """获取服务器IP"""
        try:
            return socket.gethostbyname(socket.gethostname())
        except Exception:
            return "127.0.0.1"
    
    def format(self, record):
        """
        格式化日志记录为JSON格式
        
        Args:
            record: 日志记录对象
            
        Returns:
            str: JSON格式的日志字符串
        """
        # 获取当前时间戳（毫秒）
        timestamp = int(time.time() * 1000)
        
        # 格式化时间
        log_time = datetime.fromtimestamp(record.created).strftime('%Y-%m-%d %H:%M:%S.%f')[:-3]
        
        # 获取线程信息
        thread_name = threading.current_thread().name
        
        # 获取日志级别
        level = record.levelname
        
        # 获取logger名称
        logger_name = record.name
        
        # 获取消息内容
        msg = record.getMessage()
        
        # 获取堆栈跟踪信息
        stack_trace = ""
        if record.exc_info:
            stack_trace = self.formatException(record.exc_info)
        
        # 构建JSON日志对象
        log_data = {
            "topic": "normal",
            "logtime": log_time,
            "level": level,
            "thread": thread_name,
            "logger": logger_name,
            "traceId": getattr(record, 'traceId', 'noTraceId'),
            "spanId": getattr(record, 'spanId', 'noSpanId'),
            "parentId": getattr(record, 'parentId', 'noParentId'),
            "line": record.lineno,
            "appVersion": self.app_version,
            "uid": getattr(record, 'uid', 'noUid'),
            "msg": msg,
            "context": self.context,
            "nodeIP": self.node_ip,
            "serverIP": self.server_ip,
            "clusterName": self.cluster_name,
            "host": self.hostname,
            "stackTrace": stack_trace,
            "timestamp": timestamp,
            "msgLength": len(msg),
            "grayLane": self.gray_lane
        }
        
        return json.dumps(log_data, ensure_ascii=False)
