#!/usr/bin/env python3
"""
前端启动脚本
"""

import http.server
import socketserver
import webbrowser
import os
import sys
from pathlib import Path

def start_frontend():
    """启动前端服务"""
    # 切换到前端目录
    frontend_dir = Path(__file__).parent
    os.chdir(frontend_dir)

    # 设置控制台编码为UTF-8（Windows）
    if os.name == 'nt':
        os.system('chcp 65001 >nul')
    
    # 配置HTTP服务器
    PORT = 3000
    Handler = http.server.SimpleHTTPRequestHandler
    
    print("=" * 60)
    print("IVR自动化测试平台 - 前端服务启动")
    print("=" * 60)
    print(f"前端服务地址: http://localhost:{PORT}")
    print(f"前端文件目录: {frontend_dir}")
    print()
    print("默认登录账户:")
    print("用户名: admin")
    print("密码: 123@qaz")
    print()
    print("注意：请确保后端服务已启动 (http://localhost:8000)")
    print("=" * 60)
    print()
    
    try:
        with socketserver.TCPServer(("0.0.0.0", PORT), Handler) as httpd:
            print(f"前端服务已启动，监听端口 {PORT}")
            
            # 自动打开浏览器
            try:
                webbrowser.open(f"http://localhost:{PORT}")
                print("已自动打开浏览器")
            except Exception as e:
                print(f"无法自动打开浏览器: {e}")
                print(f"请手动访问: http://localhost:{PORT}")
            
            print("按 Ctrl+C 停止服务")
            httpd.serve_forever()
            
    except KeyboardInterrupt:
        print("\n前端服务已停止")
    except OSError as e:
        if "Address already in use" in str(e):
            print(f"端口 {PORT} 已被占用，请检查是否已有服务在运行")
            print("或者修改脚本中的 PORT 变量使用其他端口")
        else:
            print(f"启动失败: {e}")

if __name__ == "__main__":
    start_frontend()
