# filename: ivr_test_freeswitch_direct.py

import pjsua2 as pj
import threading
import time
import os
import whisper
import numpy as np
import wave
from datetime import datetime
import traceback

# ==============================================================================
# 1. 配置区
# ==============================================================================
CONFIG = {
    # --- SIP 服务器和账户信息 ---
    # 【根据日志修正】SIP域名应该是服务域名，不是IP地址
    "SIP_DOMAIN": "kefu.shuhe.com",

    # 【根据日志修正】使用Kamailio代理服务器，从日志Via头中看到的代理服务器
    "SIP_PROXY": "sip:172.19.10.65:5060",

    # 你的SIP分机号或用户名，这个账户必须在FreeSWITCH上存在
    "SIP_USER": "18621869356",

    # 你的SIP账户密码
    "SIP_PASSWD": "1234",

    # 你要拨打的IVR号码 (在FreeSWITCH的拨号计划中定义的号码)
    # 常见的FreeSWITCH测试号码: *9664 (音乐保持), 1000-1019 (默认分机), 5000 (示例IVR)
    "IVR_NUMBER": "666666",  # 先测试音乐保持功能

    # --- 应用配置 (通常无需修改) ---
    "ASR_MODEL": "medium",
    "ASR_LANGUAGE": "zh",
    "RECORDINGS_DIR": "./recordings",
    "LOG_DIR": "./logs"
}

# ==============================================================================
# 2. PJSIP 核心类
# ==============================================================================

# 全局事件，用于跨线程同步
call_state_event = threading.Event()
call_media_event = threading.Event()


class MyLogWriter(pj.LogWriter):
    """自定义日志记录器，将PJSIP日志写入文件"""

    def __init__(self, log_file_path):
        super().__init__()
        self.log_file_path = str(log_file_path)  # 确保是字符串类型

    def write(self, entry):
        try:
            with open(self.log_file_path, "a", encoding="utf-8") as f:
                timestamp = datetime.now().strftime("%Y-%m-%d %H:%M:%S.%f")[:-3]
                f.write(f"[{timestamp}] {entry.threadName}: {entry.msg}\n")
        except Exception as e:
            print(f"Log write error: {e}")


class MyAccount(pj.Account):
    """封装SIP账户，处理注册状态"""

    def onRegState(self, prm):
        print(f"*** Registration State: {prm.reason} ({prm.code})")


class MyCall(pj.Call):
    """封装一个呼叫的所有逻辑，处理通话和媒体状态"""

    def __init__(self, account):
        super().__init__(account)
        self.call_state = None
        self.last_reason = None
        self.state_text = None

    def onCallState(self, prm):
        try:
            ci = self.getInfo()
            self.call_state = ci.state
            self.last_reason = ci.lastReason
            self.state_text = ci.stateText

            print(f"*** Call State: {ci.stateText}")

            if ci.state == pj.PJSIP_INV_STATE_CONFIRMED:
                print("Call confirmed - connection established")
                call_state_event.set()
            elif ci.state == pj.PJSIP_INV_STATE_DISCONNECTED:
                print(f"Call disconnected - Reason: {ci.lastReason}")
                call_state_event.set()
            elif ci.state == pj.PJSIP_INV_STATE_EARLY:
                print("Call in early state (ringing)")

        except Exception as e:
            print(f"Error in onCallState: {e}")
            call_state_event.set()

    def onCallMediaState(self, prm):
        try:
            ci = self.getInfo()
            print(f"*** Media State Changed - Media count: {len(ci.media)}")
            for i, mi in enumerate(ci.media):
                print(f"Media {i}: type={mi.type}, status={mi.status}")
                if mi.type == pj.PJMEDIA_TYPE_AUDIO and mi.status == pj.PJSUA_CALL_MEDIA_ACTIVE:
                    print("Audio media is now active")
                    call_media_event.set()
        except Exception as e:
            print(f"Error in onCallMediaState: {e}")

    def get_safe_call_state(self):
        """安全地获取呼叫状态，避免在呼叫断开后访问无效对象"""
        return {
            'state': self.call_state,
            'last_reason': self.last_reason,
            'state_text': self.state_text
        }


# ==============================================================================
# 3. 测试控制器
# ==============================================================================

class IVRTestController:
    def __init__(self, config):
        print("Initializing IVR Test Controller...")
        self.config = config
        self.log_file = None
        self.log_writer = None  # 【新增】增加一个实例变量来持有LogWriter对象
        self.setup_logging_and_dirs()

        self.ep = pj.Endpoint()
        self.ep.libCreate()

        ep_cfg = pj.EpConfig()
        ep_cfg.logConfig.level = 5
        ep_cfg.logConfig.consoleLevel = 4

        # 创建LogWriter实例并将其保存到self.log_writer中
        self.log_writer = MyLogWriter(self.log_file)
        ep_cfg.logConfig.writer = self.log_writer

        # 配置使用空音频设备，适用于无音频硬件的服务器环境
        ep_cfg.medConfig.noVad = True  # 禁用语音活动检测
        ep_cfg.medConfig.clockRate = 8000  # 设置时钟频率
        ep_cfg.medConfig.audioFramePtime = 20  # 设置音频帧时间
        self.ep.libInit(ep_cfg)
        try:
            self.ep.audDevManager().setNullDev()
            print("Null audio device configured successfully")
        except Exception as e:
            print(f"Warning: Failed to set null audio device: {e}")

        self.ep.transportCreate(pj.PJSIP_TRANSPORT_UDP, pj.TransportConfig())
        self.ep.libStart()

        # 主线程在libCreate()时已经自动注册，无需手动注册
        # 只有工作线程需要手动注册

        print(f"PJSIP Version: {self.ep.libVersion().full}")

        self.asr_model = whisper.load_model(self.config["ASR_MODEL"])
        print(f"Whisper model '{self.config['ASR_MODEL']}' loaded.")

        self.account = None
        self.current_call = None
        self.is_running = True

        self.thread = threading.Thread(target=self._worker_thread)
        self.thread.daemon = True
        self.thread.start()

    def setup_logging_and_dirs(self):
        log_dir = self.config["LOG_DIR"]
        rec_dir = self.config["RECORDINGS_DIR"]
        if not os.path.exists(log_dir): os.makedirs(log_dir)
        if not os.path.exists(rec_dir): os.makedirs(rec_dir)
        self.log_file = os.path.join(log_dir, f"ivr_test_{datetime.now().strftime('%Y%m%d_%H%M%S')}.log")
        print(f"Log file will be saved to: {self.log_file}")

    def _worker_thread(self):
        # 注册工作线程
        try:
            self.ep.libRegisterThread("worker_thread")
        except Exception as e:
            print(f"Warning: Failed to register worker thread: {e}")

        while self.is_running:
            self.ep.libHandleEvents(20)

    def setup_account(self):
        acc_cfg = pj.AccountConfig()
        acc_cfg.idUri = f"sip:{self.config['SIP_USER']}@{self.config['SIP_DOMAIN']}"
        acc_cfg.regConfig.registrarUri = f"sip:{self.config['SIP_DOMAIN']}"

        print(f"Account ID URI: {acc_cfg.idUri}")
        print(f"Registrar URI: {acc_cfg.regConfig.registrarUri}")

        if self.config.get("SIP_PROXY"):
            acc_cfg.sipConfig.proxies.append(self.config["SIP_PROXY"])
            print(f"Using proxy: {self.config['SIP_PROXY']}")

        # 配置代理认证，realm应该是kefu.shuhe.com
        cred = pj.AuthCredInfo("digest", self.config["SIP_DOMAIN"], self.config["SIP_USER"], 0, self.config["SIP_PASSWD"])
        acc_cfg.sipConfig.authCreds.append(cred)
        print(f"Configured proxy authentication for realm: {self.config['SIP_DOMAIN']}")

        self.account = MyAccount()
        self.account.create(acc_cfg)
        print("SIP account created. Waiting for registration...")
        time.sleep(3)

        # 检查注册状态
        acc_info = self.account.getInfo()
        print(f"Registration status: {acc_info.regStatus} ({acc_info.regStatusText})")
        print(f"Account is valid: {self.account.isValid()}")

        if not self.account.isValid():
            raise RuntimeError("Account is not valid after registration")

    def make_call(self):
        print(f"\n>>> Making call to '{self.config['IVR_NUMBER']}'...")
        target_uri = f"sip:{self.config['IVR_NUMBER']}@{self.config['SIP_DOMAIN']}"
        print(f"Target URI: {target_uri}")

        try:
            self.current_call = MyCall(self.account)
            prm = pj.CallOpParam(True)
            call_state_event.clear()
            call_media_event.clear()

            print("Attempting to make call...")
            self.current_call.makeCall(target_uri, prm)
            print("Call initiated successfully")

        except pj.Error as e:
            print(f"PJSIP Error during makeCall: {e}")
            print(f"Error code: {e.code if hasattr(e, 'code') else 'Unknown'}")
            print(f"Error reason: {e.reason if hasattr(e, 'reason') else 'Unknown'}")
            raise RuntimeError(f"Failed to make call: {e}")

        if not call_state_event.wait(10):
            raise RuntimeError("Call did not connect in time.")

        # 安全地检查呼叫状态
        call_state_info = self.current_call.get_safe_call_state()
        if call_state_info['state'] != pj.PJSIP_INV_STATE_CONFIRMED:
            error_msg = f"Call failed to connect. Final state: {call_state_info['state_text']}, Reason: {call_state_info['last_reason']}"
            print(f"Call connection failed: {error_msg}")

            # 提供一些常见错误的解释
            if call_state_info['last_reason'] == 'Forbidden':
                print("Possible causes:")
                print("1. The dialed number (666666) is not configured in FreeSWITCH dialplan")
                print("2. User does not have permission to dial this number")
                print("3. Authentication or authorization issue")
                print("4. Check FreeSWITCH dialplan configuration for extension 666666")

            raise RuntimeError(error_msg)

        print("Call successfully connected!")

        if not call_media_event.wait(5):
            print("Warning: Media stream did not become active.")

    def send_dtmf(self, digits):
        if not self.current_call: raise ValueError("No active call.")
        print(f"\n>>> Sending DTMF: '{digits}'")
        prm = pj.CallSendDtmfParam()
        prm.digits = digits
        self.current_call.sendDtmf(prm)
        time.sleep(1.5)

    def record_and_verify(self, expected_text, step_name, duration=8):
        if not self.current_call: raise ValueError("No active call.")

        print(f"\n--- Starting verification for step: '{step_name}' ---")
        filename = os.path.join(self.config["RECORDINGS_DIR"], f"{step_name}_{int(time.time())}.wav")
        recorder = None
        try:
            recorder = pj.AudioMediaRecorder()
            recorder.createRecorder(filename)
            audio_media = self.current_call.getAudioMedia(-1)
            audio_media.startTransmit(recorder)
            print(f"-> Recording started to '{filename}' for {duration} seconds...")
            time.sleep(duration)
        finally:
            if recorder:
                audio_media.stopTransmit(recorder)
                print("-> Recording stopped.")

        # ASR 转写
        print("-> Transcribing audio...")
        result = self.asr_model.transcribe(filename, language=self.config["ASR_LANGUAGE"], fp16=False, initial_prompt="以下是普通话的简体中文转写结果：")
        transcribed_text = result['text'].strip()
        print(f"-> ASR Result: '{transcribed_text}'")

        # 验证 - 使用更宽松的匹配方式
        print(f"-> Verifying against expected text: '{expected_text}'")

        # 将文本转换为小写并移除标点符号，以便更宽松的匹配
        import re
        transcribed_lower = re.sub(r'[^\w\s]', '', transcribed_text.lower())
        expected_lower = re.sub(r'[^\w\s]', '', expected_text.lower())

        # 检查预期文本的关键词是否在转写文本中
        keywords = expected_lower.split()
        matched_keywords = [keyword for keyword in keywords if keyword in transcribed_lower]

        # 如果匹配了至少一半的关键词，就认为验证通过
        if len(matched_keywords) >= len(keywords) / 2:
            print("--- Verification PASSED ---")
            return True
        else:
            print(f"--- Verification FAILED: Expected '{expected_text}', but got '{transcribed_text}' ---")
            return False

    def teardown(self):
        """清理资源并关闭PJSIP"""
        print("\n>>> Tearing down test environment...")
        try:
            # 先挂断电话 - 修改这部分代码
            if self.current_call:
                try:
                    if self.current_call.isActive():
                        prm = pj.CallOpParam(True)
                        self.current_call.hangup(prm)
                        time.sleep(1)  # 给一点时间让挂断完成
                    # 重要：清除对呼叫的引用
                    self.current_call = None
                except Exception as e:
                    print(f"Error hanging up call: {e}")
                    self.current_call = None  # 确保在异常情况下也清除引用

            # 停止运行标志
            self.is_running = False

            # 等待工作线程结束
            if hasattr(self, 'thread') and self.thread and self.thread.is_alive():
                self.thread.join(timeout=2)

            # 注销账户前先确保没有活动呼叫
            time.sleep(1)  # 给一点额外时间让所有呼叫状态更新

            # 注销账户
            if hasattr(self, 'account') and self.account and self.account.isValid():
                try:
                    self.account.shutdown()
                    time.sleep(1)  # 给一点时间让注销完成
                    self.account = None  # 清除引用
                except Exception as e:
                    print(f"Error shutting down account: {e}")
                    self.account = None  # 确保在异常情况下也清除引用

            # 关闭PJSIP
            if self.ep:
                try:
                    # 在销毁前处理任何待处理的事件
                    for _ in range(5):
                        self.ep.libHandleEvents(10)
                        time.sleep(0.1)

                    self.ep.libDestroy()
                    self.ep = None
                except Exception as e:
                    print(f"Error destroying endpoint: {e}")
                    self.ep = None  # 确保在异常情况下也清除引用

            print("Teardown complete.")
        except Exception as e:
            print(f"Error during teardown: {e}")


# ==============================================================================
# 4. 测试用例
# ==============================================================================

def run_ivr_main_flow_test(controller):
    """一个完整的测试用例，演示如何使用Controller"""
    print("\n" + "=" * 50)
    print("  Starting Test Case: IVR Main Flow")
    print("=" * 50)

    try:
        controller.make_call()

        welcome_result = controller.record_and_verify(
            expected_text="欢迎致电",
            step_name="welcome",
            duration=20
        )

        if not welcome_result:
            print("Warning: Welcome prompt verification failed, but continuing test...")

        controller.send_dtmf('1')
        menu_result = controller.record_and_verify(
            expected_text="还款入账",
            step_name="menu_1",
            duration=12
        )

        if not menu_result:
            print("Warning: Menu prompt verification failed, but continuing test...")

        controller.send_dtmf('2')
        transfer_result = controller.record_and_verify(
            expected_text="身份证号码",
            step_name="menu_2",
            duration=12
        )

        if not transfer_result:
            print("Warning: Transfer prompt verification failed")

        controller.send_dtmf('31002119921228063*#')
        transfer_result = controller.record_and_verify(
            expected_text="余额不足",
            step_name="menu_3",
            duration=10
        )

        if not transfer_result:
            print("Warning: Transfer prompt verification failed")

        # 检查整体测试结果
        if welcome_result and menu_result and transfer_result:
            print("\n[SUCCESS] All test steps passed!")
        else:
            print("\n[PARTIAL SUCCESS] Some verification steps failed, but test completed")

    except Exception as e:
        print(f"\n[ERROR] Test step failed with exception: {e}")
        import traceback
        traceback.print_exc()


# ==============================================================================
# 5. 主程序入口
# ==============================================================================

def main():
    print("\n--- Test Configuration (Direct to FreeSWITCH) ---")
    for key, value in CONFIG.items():
        print(f"{key}: {'*' * len(value) if 'PASSWD' in key else value}")
    print("--------------------------------------------------\n")

    controller = None
    try:
        controller = IVRTestController(CONFIG)
        controller.setup_account()
        run_ivr_main_flow_test(controller)
    except Exception as e:
        print(f"\n[FATAL ERROR] An uncaught exception occurred: {e}")
        traceback.print_exc()
    finally:
        if controller:
            controller.teardown()


if __name__ == "__main__":
    main()