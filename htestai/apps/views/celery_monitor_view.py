"""
Celery 监控视图
提供 Celery Worker 和任务状态的监控接口
"""
import json
from rest_framework.decorators import api_view
from django.http import JsonResponse
from celery import current_app
from utils.logger_utils import get_logger, log_api_request

# 获取日志记录器
logger = get_logger('celery_monitor_view')


@api_view(['GET'])
@log_api_request
def celery_worker_status(request):
    """
    获取 Celery Worker 状态和统计信息
    
    返回信息包括:
    - 活跃的 Worker 列表
    - Worker 统计信息（CPU、内存、任务数等）
    - 已注册的任务列表
    - Worker 配置信息
    
    :param request: Django 请求对象
    :return: JsonResponse 包含 Worker 状态信息
    """
    try:
        # 获取 Celery 控制接口
        inspect = current_app.control.inspect()
        
        # 获取活跃的 Worker
        active_workers = inspect.active()
        if active_workers is None:
            active_workers = {}
        
        # 获取 Worker 统计信息
        stats = inspect.stats()
        if stats is None:
            stats = {}
        
        # 获取已注册的任务
        registered = inspect.registered()
        if registered is None:
            registered = {}
        
        # 获取 Worker 配置信息
        conf = inspect.conf()
        if conf is None:
            conf = {}
        
        # 获取 Worker 的预留任务
        reserved = inspect.reserved()
        if reserved is None:
            reserved = {}
        
        # 获取计划中的任务
        scheduled = inspect.scheduled()
        if scheduled is None:
            scheduled = {}
        
        # 构建响应数据
        worker_list = []
        total_active_tasks = 0
        total_reserved_tasks = 0
        total_scheduled_tasks = 0
        
        for worker_name, worker_stats in stats.items():
            active_tasks = active_workers.get(worker_name, [])
            reserved_tasks = reserved.get(worker_name, [])
            scheduled_tasks = scheduled.get(worker_name, [])
            
            total_active_tasks += len(active_tasks)
            total_reserved_tasks += len(reserved_tasks)
            total_scheduled_tasks += len(scheduled_tasks)
            
            worker_info = {
                'worker_name': worker_name,
                'status': 'online' if worker_name in active_workers else 'offline',
                'stats': {
                    'pool': worker_stats.get('pool', {}),
                    'total': worker_stats.get('total', {}),
                    'rusage': worker_stats.get('rusage', {}),
                    'clock': worker_stats.get('clock', 0),
                },
                'tasks': {
                    'active_count': len(active_tasks),
                    'reserved_count': len(reserved_tasks),
                    'scheduled_count': len(scheduled_tasks),
                },
                'registered_tasks': registered.get(worker_name, []),
            }
            worker_list.append(worker_info)
        
        # 汇总所有已注册的任务（去重）
        all_registered_tasks = set()
        for tasks in registered.values():
            all_registered_tasks.update(tasks)
        
        response_data = {
            'success': True,
            'data': {
                'workers': {
                    'total': len(worker_list),
                    'online': len([w for w in worker_list if w['status'] == 'online']),
                    'offline': len([w for w in worker_list if w['status'] == 'offline']),
                    'list': worker_list,
                },
                'tasks': {
                    'total_active': total_active_tasks,
                    'total_reserved': total_reserved_tasks,
                    'total_scheduled': total_scheduled_tasks,
                    'registered_tasks': sorted(list(all_registered_tasks)),
                    'registered_count': len(all_registered_tasks),
                },
                'broker_url': current_app.conf.broker_url if hasattr(current_app.conf, 'broker_url') else None,
                'result_backend': current_app.conf.result_backend if hasattr(current_app.conf, 'result_backend') else None,
            }
        }
        
        logger.info(f"成功获取 Celery Worker 状态: {len(worker_list)} 个 Worker")
        return JsonResponse(response_data)
        
    except Exception as e:
        logger.error(f"获取 Celery Worker 状态失败: {e}", exc_info=True)
        return JsonResponse({
            'success': False,
            'error': f'获取 Worker 状态失败: {str(e)}'
        }, status=500)


@api_view(['GET'])
@log_api_request
def celery_task_status(request):
    """
    获取 Celery 任务状态信息
    
    返回信息包括:
    - 活跃任务列表（正在执行的任务）
    - 保留任务列表（已预留给 Worker 但未开始执行）
    - 计划任务列表（延迟执行的任务）
    - 任务详情（任务ID、名称、参数等）
    
    查询参数:
    - worker: 可选，指定 Worker 名称，只返回该 Worker 的任务
    - task_type: 可选，任务类型过滤 (active/reserved/scheduled)，默认返回所有类型
    
    :param request: Django 请求对象
    :return: JsonResponse 包含任务状态信息
    """
    try:
        # 获取查询参数
        worker_name = request.GET.get('worker', None)
        task_type = request.GET.get('task_type', 'all')  # all, active, reserved, scheduled
        
        # 获取 Celery 控制接口
        inspect = current_app.control.inspect()
        
        # 根据查询参数获取任务信息
        tasks_data = {
            'active': [],
            'reserved': [],
            'scheduled': [],
        }
        
        # 获取活跃任务
        if task_type in ['all', 'active']:
            active_tasks = inspect.active()
            if active_tasks:
                for worker, tasks in active_tasks.items():
                    if worker_name is None or worker == worker_name:
                        for task in tasks:
                            tasks_data['active'].append({
                                'worker': worker,
                                'task_id': task.get('id'),
                                'task_name': task.get('name'),
                                'args': task.get('args', []),
                                'kwargs': task.get('kwargs', {}),
                                'time_start': task.get('time_start'),
                                'acknowledged': task.get('acknowledged', False),
                            })
        
        # 获取保留任务
        if task_type in ['all', 'reserved']:
            reserved_tasks = inspect.reserved()
            if reserved_tasks:
                for worker, tasks in reserved_tasks.items():
                    if worker_name is None or worker == worker_name:
                        for task in tasks:
                            tasks_data['reserved'].append({
                                'worker': worker,
                                'task_id': task.get('id'),
                                'task_name': task.get('name'),
                                'args': task.get('args', []),
                                'kwargs': task.get('kwargs', {}),
                            })
        
        # 获取计划任务
        if task_type in ['all', 'scheduled']:
            scheduled_tasks = inspect.scheduled()
            if scheduled_tasks:
                for worker, tasks in scheduled_tasks.items():
                    if worker_name is None or worker == worker_name:
                        for task in tasks:
                            tasks_data['scheduled'].append({
                                'worker': worker,
                                'task_id': task.get('request', {}).get('id'),
                                'task_name': task.get('request', {}).get('task'),
                                'args': task.get('request', {}).get('args', []),
                                'kwargs': task.get('request', {}).get('kwargs', {}),
                                'eta': task.get('eta'),
                                'expires': task.get('expires'),
                            })
        
        # 统计信息
        stats = {
            'active_count': len(tasks_data['active']),
            'reserved_count': len(tasks_data['reserved']),
            'scheduled_count': len(tasks_data['scheduled']),
            'total_count': len(tasks_data['active']) + len(tasks_data['reserved']) + len(tasks_data['scheduled']),
        }
        
        # 构建响应数据
        response_data = {
            'success': True,
            'data': {
                'stats': stats,
                'tasks': {
                    'active': tasks_data['active'],
                    'reserved': tasks_data['reserved'],
                    'scheduled': tasks_data['scheduled'],
                },
                'filters': {
                    'worker': worker_name,
                    'task_type': task_type,
                }
            }
        }
        
        logger.info(f"成功获取 Celery 任务状态: 活跃={stats['active_count']}, "
                   f"保留={stats['reserved_count']}, 计划={stats['scheduled_count']}")
        return JsonResponse(response_data)
        
    except Exception as e:
        logger.error(f"获取 Celery 任务状态失败: {e}", exc_info=True)
        return JsonResponse({
            'success': False,
            'error': f'获取任务状态失败: {str(e)}'
        }, status=500)

