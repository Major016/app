#!/usr/bin/env python3
"""
生产环境启动脚本 - 不启用热重载
"""

import uvicorn
import os
import sys

def main():
    """启动生产环境服务"""
    print("=" * 50)
    print("启动生产环境后端服务")
    print("- 热重载: 关闭")
    print("- 端口: 8000")
    print("- 主机: 0.0.0.0")
    print("=" * 50)
    
    try:
        uvicorn.run(
            "main:app",
            host="0.0.0.0",
            port=8000,
            reload=False,  # 生产环境关闭热重载
            log_level="info",
            access_log=True
        )
    except KeyboardInterrupt:
        print("\n服务已停止")
    except Exception as e:
        print(f"启动失败: {e}")
        sys.exit(1)

if __name__ == "__main__":
    main()
