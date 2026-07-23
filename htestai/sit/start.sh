#!/bin/sh

# 设置环境变量
export DJANGO_SETTINGS_MODULE=htestai.settings.sit

# 创建日志目录
mkdir -p /var/htestai/logs

# 启动高优先级 Celery Worker（后台运行）
nohup celery -A htestai worker \
    -Q high_priority \
    -n worker_high@%h \
    -l info \
    --concurrency=1 \
    --logfile=/var/htestai/logs/celery_worker_high.log \
    --pidfile=/var/htestai/logs/celery_worker_high.pid \
    > /var/htestai/logs/celery_worker_high_console.log 2>&1 &

# 启动普通优先级 Celery Worker（后台运行）
# 本地启动 celery -A htestai worker -Q normal_priority -n worker_normal@%h -l info -E
nohup celery -A htestai worker \
    -Q normal_priority \
    -n worker_normal@%h \
    -l info \
    --concurrency=2 \
    --logfile=/var/htestai/logs/celery_worker_normal.log \
    --pidfile=/var/htestai/logs/celery_worker_normal.pid \
    > /var/htestai/logs/celery_worker_normal_console.log 2>&1 &

# 启动默认队列 Celery Worker（后台运行）
nohup celery -A htestai worker \
    -Q default \
    -n worker_default@%h \
    -l info \
    --concurrency=2 \
    --logfile=/var/htestai/logs/celery_worker_default.log \
    --pidfile=/var/htestai/logs/celery_worker_default.pid \
    > /var/htestai/logs/celery_worker_default_console.log 2>&1 &

# 等待 Celery 启动
sleep 3

# 收集静态文件（如果需要，取消注释）
# python3 manage.py collectstatic --noinput

# 启动 uWSGI（前台运行）
uwsgi --ini sit/uwsgi.ini
