#!/usr/bin/env python3
"""
IVR自动化测试平台 - 快速启动脚本
支持一键启动前后端服务，适用于开发和演示环境
"""

import os
import sys
import time
import subprocess
import threading
import signal
from pathlib import Path

class QuickStart:
    def __init__(self):
        self.project_root = Path(__file__).parent
        self.backend_dir = self.project_root / "backend"
        self.frontend_dir = self.project_root / "frontend"
        self.processes = []
        
    def check_python(self):
        """检查Python版本"""
        if sys.version_info < (3, 8):
            print("❌ 错误: 需要Python 3.8或更高版本")
            print(f"   当前版本: {sys.version}")
            return False
        print(f"✅ Python版本检查通过: {sys.version.split()[0]}")
        return True
    
    def check_dependencies(self):
        """检查基础依赖"""
        print("🔍 检查依赖包...")
        required_packages = [
            "fastapi", "uvicorn", "sqlalchemy", "aiomysql", 
            "python-jose", "passlib", "pydantic"
        ]
        
        missing_packages = []
        for package in required_packages:
            try:
                __import__(package.replace("-", "_"))
                print(f"  ✅ {package}")
            except ImportError:
                print(f"  ❌ {package}")
                missing_packages.append(package)
        
        if missing_packages:
            print(f"\n❌ 缺少依赖包: {', '.join(missing_packages)}")
            print("请运行以下命令安装:")
            print("pip install -r requirements-basic.txt")
            return False
        
        print("✅ 依赖包检查通过")
        return True
    
    def setup_environment(self):
        """设置环境"""
        print("🔧 设置环境...")
        
        # 创建.env文件（如果不存在）
        env_file = self.backend_dir / ".env"
        env_example = self.project_root / ".env.example"
        
        if not env_file.exists() and env_example.exists():
            import shutil
            shutil.copy(env_example, env_file)
            print(f"  ✅ 创建配置文件: {env_file}")
        
        # 创建必要目录
        dirs_to_create = [
            self.backend_dir / "logs",
            self.backend_dir / "recordings"
        ]
        
        for dir_path in dirs_to_create:
            dir_path.mkdir(exist_ok=True)
            print(f"  ✅ 创建目录: {dir_path}")
        
        print("✅ 环境设置完成")
    
    def start_backend(self):
        """启动后端服务"""
        print("🚀 启动后端服务...")
        
        # 切换到backend目录
        os.chdir(self.backend_dir)
        
        # 启动命令
        cmd = [sys.executable, "-m", "uvicorn", "main:app", 
               "--host", "0.0.0.0", "--port", "8000", "--reload"]
        
        try:
            process = subprocess.Popen(
                cmd,
                stdout=subprocess.PIPE,
                stderr=subprocess.STDOUT,
                universal_newlines=True,
                bufsize=1
            )
            self.processes.append(("backend", process))
            
            # 等待服务启动
            print("  等待后端服务启动...")
            time.sleep(3)
            
            if process.poll() is None:
                print("  ✅ 后端服务启动成功 (http://localhost:8000)")
                return True
            else:
                print("  ❌ 后端服务启动失败")
                return False
                
        except Exception as e:
            print(f"  ❌ 启动后端服务失败: {e}")
            return False
    
    def start_frontend(self):
        """启动前端服务"""
        print("🌐 启动前端服务...")
        
        # 切换到frontend目录
        os.chdir(self.frontend_dir)
        
        # 启动命令
        cmd = [sys.executable, "start_frontend.py"]
        
        try:
            process = subprocess.Popen(
                cmd,
                stdout=subprocess.PIPE,
                stderr=subprocess.STDOUT,
                universal_newlines=True,
                bufsize=1
            )
            self.processes.append(("frontend", process))
            
            # 等待服务启动
            print("  等待前端服务启动...")
            time.sleep(2)
            
            if process.poll() is None:
                print("  ✅ 前端服务启动成功 (http://localhost:3000)")
                return True
            else:
                print("  ❌ 前端服务启动失败")
                return False
                
        except Exception as e:
            print(f"  ❌ 启动前端服务失败: {e}")
            return False
    
    def monitor_processes(self):
        """监控进程状态"""
        def monitor():
            while True:
                time.sleep(5)
                for name, process in self.processes:
                    if process.poll() is not None:
                        print(f"⚠️  {name}服务已停止")
                        return
        
        monitor_thread = threading.Thread(target=monitor, daemon=True)
        monitor_thread.start()
    
    def cleanup(self):
        """清理进程"""
        print("\n🛑 正在停止服务...")
        for name, process in self.processes:
            if process.poll() is None:
                print(f"  停止{name}服务...")
                process.terminate()
                try:
                    process.wait(timeout=5)
                except subprocess.TimeoutExpired:
                    process.kill()
        print("✅ 所有服务已停止")
    
    def show_info(self):
        """显示系统信息"""
        print("\n" + "="*60)
        print("🎉 IVR自动化测试平台启动成功!")
        print("="*60)
        print("📱 前端地址: http://localhost:3000")
        print("🔧 后端API: http://localhost:8000")
        print("📚 API文档: http://localhost:8000/docs")
        print("👤 默认账户: admin / 123@qaz")
        print("="*60)
        print("💡 使用提示:")
        print("  - 首次登录请修改默认密码")
        print("  - 在配置管理中设置SIP服务器信息")
        print("  - 创建测试用例并添加到执行集")
        print("  - 按Ctrl+C停止所有服务")
        print("="*60)
    
    def run(self):
        """主运行函数"""
        print("🚀 IVR自动化测试平台 - 快速启动")
        print("="*50)
        
        # 检查环境
        if not self.check_python():
            return 1
        
        if not self.check_dependencies():
            return 1
        
        # 设置环境
        self.setup_environment()
        
        # 注册信号处理
        signal.signal(signal.SIGINT, lambda s, f: self.cleanup() or sys.exit(0))
        signal.signal(signal.SIGTERM, lambda s, f: self.cleanup() or sys.exit(0))
        
        try:
            # 启动后端
            if not self.start_backend():
                return 1
            
            # 启动前端
            if not self.start_frontend():
                return 1
            
            # 显示信息
            self.show_info()
            
            # 监控进程
            self.monitor_processes()
            
            # 保持运行
            try:
                while True:
                    time.sleep(1)
            except KeyboardInterrupt:
                pass
                
        finally:
            self.cleanup()
        
        return 0

def main():
    """主函数"""
    try:
        starter = QuickStart()
        return starter.run()
    except Exception as e:
        print(f"❌ 启动失败: {e}")
        return 1

if __name__ == "__main__":
    sys.exit(main())
