#!/usr/bin/env python3
"""
开发环境启动脚本 - 启用热重载
"""

import uvicorn
import os
import sys

def main():
    """启动开发环境服务"""
    print("=" * 50)
    print("启动开发环境后端服务")
    print("- 热重载: 开启")
    print("- 端口: 8000")
    print("- 主机: 0.0.0.0")
    print("- 注意: 文件变化时会自动重启服务")
    print("=" * 50)
    
    try:
        uvicorn.run(
            "main:app",
            host="0.0.0.0",
            port=8000,
            reload=True,  # 开发环境启用热重载
            log_level="info",
            access_log=True,
            reload_dirs=["./"]  # 指定监控目录
        )
    except KeyboardInterrupt:
        print("\n服务已停止")
    except Exception as e:
        print(f"启动失败: {e}")
        sys.exit(1)

if __name__ == "__main__":
    main()
