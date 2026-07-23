# 文件名: ivr_test_cn.py
# -*- coding: utf-8 -*-

import pjsua2 as pj
import threading
import time
import os
import whisper
import numpy as np
import wave
from datetime import datetime
import traceback
import re
import logging

# ==============================================================================
# 0. 日志配置
# ==============================================================================
# 配置日志记录器
logging.basicConfig(
    level=logging.INFO,  # 设置日志级别，可以是 DEBUG, INFO, WARNING, ERROR, CRITICAL
    format='%(asctime)s - %(levelname)s - %(message)s',
    datefmt='%Y-%m-%d %H:%M:%S'
)
logger = logging.getLogger(__name__)

# ==============================================================================
# 1. PJSIP 核心类
# ==============================================================================

# 用于跨线程同步的全局事件
call_state_event = threading.Event()
call_media_event = threading.Event()


class MyLogWriter(pj.LogWriter):
    """自定义日志记录器，将PJSIP底层的日志写入文件。"""

    def __init__(self, log_file_path):
        super().__init__()
        self.log_file_path = str(log_file_path)

    def write(self, entry):
        # 注意：这里的日志非常底层，为了不与上层应用日志混淆，我们直接写入文件
        # 不使用应用级的 logger 对象
        try:
            with open(self.log_file_path, "a", encoding="utf-8") as f:
                timestamp = datetime.now().strftime("%Y-%m-%d %H:%M:%S.%f")[:-3]
                f.write(f"[{timestamp}] PJSIP-{entry.threadName}: {entry.msg}\n")
        except Exception as e:
            # 在底层日志写入失败时，使用 print 是可接受的，以避免无限循环
            print(f"底层日志写入错误: {e}")


class MyAccount(pj.Account):
    """代表一个SIP账户，并处理其注册状态。"""

    def onRegState(self, prm):
        logger.info(f"*** 注册状态变更: {prm.reason} (代码: {prm.code})")


class MyCall(pj.Call):
    """代表一个单独的呼叫，处理其通话和媒体状态。"""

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

            logger.info(f"*** 呼叫状态变更: {ci.stateText}")

            if ci.state == pj.PJSIP_INV_STATE_CONFIRMED:
                logger.info("呼叫已确认 - 连接成功建立")
                call_state_event.set()
            elif ci.state == pj.PJSIP_INV_STATE_DISCONNECTED:
                logger.info(f"呼叫已断开 - 原因: {ci.lastReason}")
                call_state_event.set()
            elif ci.state == pj.PJSIP_INV_STATE_EARLY:
                logger.info("呼叫处于早期状态 (振铃中)")

        except Exception as e:
            logger.error(f"onCallState回调中发生错误: {e}")
            call_state_event.set()

    def onCallMediaState(self, prm):
        try:
            ci = self.getInfo()
            logger.debug(f"*** 媒体状态变更 - 媒体流数量: {len(ci.media)}")
            for i, mi in enumerate(ci.media):
                if mi.type == pj.PJMEDIA_TYPE_AUDIO and mi.status == pj.PJSUA_CALL_MEDIA_ACTIVE:
                    logger.info("音频媒体流已激活")
                    call_media_event.set()
        except Exception as e:
            logger.error(f"onCallMediaState回调中发生错误: {e}")

    def get_safe_call_state(self):
        """安全地获取呼叫状态，以避免在呼叫断开后访问无效对象。"""
        return {
            'state': self.call_state,
            'last_reason': self.last_reason,
            'state_text': self.state_text
        }


# ==============================================================================
# 2. IVR 测试控制器
# ==============================================================================

class IVRTestController:
    """管理PJSIP测试通话的整个生命周期。"""

    def __init__(self, base_config):
        logger.info("正在初始化IVR测试控制器...")
        self.base_config = base_config
        self.log_file = None
        self.log_writer = None
        self.setup_logging_and_dirs()

        self.ep = pj.Endpoint()
        self.ep.libCreate()

        ep_cfg = pj.EpConfig()
        ep_cfg.logConfig.level = 5
        ep_cfg.logConfig.consoleLevel = 4
        self.log_writer = MyLogWriter(self.log_file)
        ep_cfg.logConfig.writer = self.log_writer

        ep_cfg.medConfig.noVad = True
        ep_cfg.medConfig.clockRate = 8000
        ep_cfg.medConfig.audioFramePtime = 20
        self.ep.libInit(ep_cfg)
        try:
            self.ep.audDevManager().setNullDev()
            logger.info("空音频设备配置成功。")
        except Exception as e:
            logger.warning(f"设置空音频设备失败: {e}")

        self.ep.transportCreate(pj.PJSIP_TRANSPORT_UDP, pj.TransportConfig())
        self.ep.libStart()

        logger.info(f"PJSIP版本: {self.ep.libVersion().full}")

        self.asr_model = whisper.load_model(self.base_config["ASR_MODEL"])
        logger.info(f"Whisper模型 '{self.base_config['ASR_MODEL']}' 已加载。")

        self.account = None
        self.current_call = None
        self.is_running = True

        self.thread = threading.Thread(target=self._worker_thread)
        self.thread.daemon = True
        self.thread.start()

    def setup_logging_and_dirs(self):
        log_dir = self.base_config["LOG_DIR"]
        rec_dir = self.base_config["RECORDINGS_DIR"]
        if not os.path.exists(log_dir): os.makedirs(log_dir)
        if not os.path.exists(rec_dir): os.makedirs(rec_dir)
        self.log_file = os.path.join(log_dir, f"pjsip_log_{datetime.now().strftime('%Y%m%d_%H%M%S')}.log")
        logger.info(f"PJSIP底层日志将保存至: {self.log_file}")

    def _worker_thread(self):
        try:
            self.ep.libRegisterThread("worker_thread")
        except Exception as e:
            logger.warning(f"注册工作线程失败: {e}")
        while self.is_running:
            self.ep.libHandleEvents(20)

    def dial(self, sip_config, callee_number):
        """使用动态配置来建立账户并发起呼叫。"""
        logger.info("=" * 20 + " 动作: 拨号 " + "=" * 20)
        # --- 1. 建立账户 ---
        acc_cfg = pj.AccountConfig()
        acc_cfg.idUri = f"sip:{sip_config['SIP_USER']}@{sip_config['SIP_DOMAIN']}"
        acc_cfg.regConfig.registrarUri = f"sip:{sip_config['SIP_DOMAIN']}"
        logger.info(f"账户ID (URI): {acc_cfg.idUri}")

        if sip_config.get("SIP_PROXY"):
            acc_cfg.sipConfig.proxies.append(sip_config["SIP_PROXY"])
            logger.info(f"使用代理: {sip_config['SIP_PROXY']}")

        cred = pj.AuthCredInfo("digest", sip_config["SIP_DOMAIN"], sip_config["SIP_USER"], 0, sip_config["SIP_PASSWD"])
        acc_cfg.sipConfig.authCreds.append(cred)
        logger.info("已配置代理认证。")

        self.account = MyAccount()
        self.account.create(acc_cfg)
        logger.info("SIP账户已创建，等待注册...")
        time.sleep(3)  # 等待注册完成

        if not self.account.getInfo().regIsActive:
            raise RuntimeError(f"账户注册失败: {self.account.getInfo().regStatusText}")
        logger.info("账户注册成功。")

        # --- 2. 发起呼叫 ---
        logger.info(f">>> 正在呼叫 '{callee_number}'...")
        target_uri = f"sip:{callee_number}@{sip_config['SIP_DOMAIN']}"
        logger.info(f"目标URI: {target_uri}")
        try:
            self.current_call = MyCall(self.account)
            prm = pj.CallOpParam(True)
            call_state_event.clear()
            call_media_event.clear()
            self.current_call.makeCall(target_uri, prm)
        except pj.Error as e:
            raise RuntimeError(f"发起呼叫失败: {e}")

        if not call_state_event.wait(10):
            raise RuntimeError("呼叫在10秒内未连接。")

        call_state_info = self.current_call.get_safe_call_state()
        if call_state_info['state'] != pj.PJSIP_INV_STATE_CONFIRMED:
            raise RuntimeError(
                f"呼叫失败。最终状态: {call_state_info['state_text']}, 原因: {call_state_info['last_reason']}")

        logger.info("呼叫连接成功！")
        if not call_media_event.wait(5):
            logger.warning("媒体流在5秒内未激活。")

    def send_dtmf(self, digits):
        """在活动的通话中发送DTMF按键。"""
        if not self.current_call or not self.current_call.isActive():
            raise ValueError("无法发送DTMF：没有活动的通话。")
        logger.info("=" * 20 + f" 动作: 按键 ({digits}) " + "=" * 20)
        prm = pj.CallSendDtmfParam()
        prm.digits = digits
        self.current_call.sendDtmf(prm)
        logger.info(f"DTMF '{digits}' 已发送。")

    def record_and_verify(self, expected_text, step_name, duration=5):
        """从通话中录制音频，并与预期文本进行验证。"""
        if not self.current_call or not self.current_call.isActive():
            logger.warning(f"--- 步骤 '{step_name}' 的验证已跳过: 通话不活跃。---")
            return False

        if duration <= 0:
            logger.info(f"步骤 '{step_name}' 的验证已跳过，因为持续时间为零。")
            return True

        logger.info(f"\n--- 开始验证步骤: '{step_name}' (录音 {duration} 秒) ---")
        filename = os.path.join(self.base_config["RECORDINGS_DIR"], f"{step_name}_{int(time.time())}.wav")
        recorder = None
        audio_media = None

        try:
            recorder = pj.AudioMediaRecorder()
            recorder.createRecorder(filename)
            audio_media = self.current_call.getAudioMedia(-1)
            audio_media.startTransmit(recorder)
            logger.info(f"-> 开始录音至 '{filename}'...")

            for _ in range(duration):
                if not self.current_call.isActive():
                    logger.warning("\n-> 通话在录音过程中意外断开。")
                    break
                time.sleep(1)

        finally:
            if recorder and audio_media and self.current_call and self.current_call.isActive():
                try:
                    audio_media.stopTransmit(recorder)
                    logger.info("-> 录音已停止。")
                except pj.Error as e:
                    logger.warning(f"-> 停止录音时发生错误，但测试继续。错误: {e}")
            else:
                logger.info("-> 由于通话已断开，录音已提前停止。")

        logger.info("-> 正在转写音频...")
        if not os.path.exists(filename) or os.path.getsize(filename) == 0:
            logger.warning("-> ASR转写跳过: 录音文件不存在或为空。")
            return expected_text == ""

        result = self.asr_model.transcribe(filename, language=self.base_config["ASR_LANGUAGE"], fp16=False,
                                           initial_prompt="以下是普通话的简体中文转写结果：")
        transcribed_text = result['text'].strip()
        logger.info(f"-> ASR转写结果: '{transcribed_text}'")

        if not expected_text:
            logger.info("--- 验证跳过 (没有提供预期文本) ---")
            return True

        logger.info(f"-> 正在与预期文本进行比对: '{expected_text}'")
        if expected_text.lower() in transcribed_text.lower():
            logger.info("--- 验证通过 ---")
            return True
        else:
            logger.error(f"--- 验证失败: 期望找到 '{expected_text}', 但实际为 '{transcribed_text}' ---")
            return False

    def hangup(self):
        """挂断当前通话。"""
        logger.info("=" * 20 + " 动作: 挂断 " + "=" * 20)
        if self.current_call and self.current_call.isActive():
            prm = pj.CallOpParam(True)
            self.current_call.hangup(prm)
            logger.info("挂断信号已发送。")
        else:
            logger.info("没有活动的通话可供挂断。")
        # teardown方法将处理完整的资源清理
        self.teardown()

    def teardown(self):
        """清理所有资源。"""
        logger.info(">>> 正在清理测试环境...")
        try:
            if self.current_call:
                self.current_call = None

            self.is_running = False
            if hasattr(self, 'thread') and self.thread.is_alive():
                self.thread.join(timeout=2)

            if self.account and self.account.isValid():
                self.account.shutdown()
                time.sleep(1)
                self.account = None

            if self.ep:
                self.ep.libDestroy()
                self.ep = None

            logger.info("清理完成。")
        except Exception as e:
            logger.critical(f"清理资源时发生严重错误: {e}\n{traceback.format_exc()}")


# ==============================================================================
# 3. 动态配置服务 (占位符)
# ==============================================================================
def get_sip_config_from_service(caller_id):
    """
    模拟从服务获取SIP凭证的占位符函数。
    在真实场景中，这里应该查询数据库或外部API。
    """
    logger.info(f"\n正在为号码 {caller_id} 获取SIP配置...")
    # 这是一个模拟响应，请用您的实际服务逻辑替换它。
    if caller_id == "18621869356":
        return {
            "SIP_DOMAIN": "kefu.shuhe.com",
            "SIP_PROXY": "sip:172.19.10.65:5060",
            "SIP_USER": "18621869356",
            "SIP_PASSWD": "1234",
        }
    else:
        raise ValueError(f"没有找到号码 '{caller_id}' 的SIP配置。")


# ==============================================================================
# 4. 主测试执行逻辑
# ==============================================================================
def main():
    # --- 测试用例定义 ---
    # 在一个字典列表中定义测试步骤。
    test_steps = [
        {"step_order": 1, "action": "0", "value": "18621869356,666666", "wait_duration": 10, "expected_value": "欢迎致电"},
        {"step_order": 2, "action": "1", "value": "1", "wait_duration": 10, "expected_value": "还款入账"},
        {"step_order": 3, "action": "1", "value": "2", "wait_duration": 10, "expected_value": "身份证号码"},
        {"step_order": 4, "action": "1", "value": "31002119921228063*#", "wait_duration": 10, "expected_value": "余额不足"},
        {"step_order": 5, "action": "2", "value": "", "wait_duration": 0, "expected_value": ""},
    ]

    # --- 基础应用配置 ---
    base_config = {
        "ASR_MODEL": "medium",
        "ASR_LANGUAGE": "zh",
        "RECORDINGS_DIR": "./recordings_cn",  # 使用新的目录以示区别
        "LOG_DIR": "./logs_cn"
    }

    logger.info("--- 开始动态IVR测试 ---")
    logger.info(f"在测试用例中找到 {len(test_steps)} 个步骤。")

    controller = None
    all_steps_passed = True

    try:
        for step in test_steps:
            step_order = step.get("step_order")
            action_raw = str(step.get("action"))
            action_map = {"0": "拨号", "1": "按键", "2": "挂断"}
            action = action_map.get(action_raw, "未知")
            action_value = step.get("value", "")
            wait_duration = step.get("wait_duration", 0)
            expected_value = step.get("expected_value", "")

            logger.info(
                f"\n--- 正在执行步骤 {step_order}: 动作='{action}', 值='{action_value}', 等待={wait_duration}秒 ---")

            # --- 动作处理 ---
            if action == "拨号":
                if controller:
                    logger.warning("警告: 控制器实例已存在。正在销毁旧实例。")
                    controller.teardown()

                caller, callee = [v.strip() for v in action_value.split(',')]
                sip_config = get_sip_config_from_service(caller)

                # 将基础配置和SIP配置合并
                full_config = {**base_config, **sip_config}

                controller = IVRTestController(full_config)
                controller.dial(sip_config, callee)

            elif action == "按键":
                if not controller:
                    raise RuntimeError("无法执行 '按键' 动作: 没有活动的通话。'拨号' 必须是第一步。")
                time.sleep(1)  # 在按键前短暂延时，让IVR系统准备就绪
                controller.send_dtmf(action_value)

            elif action == "挂断":
                if not controller:
                    logger.warning("警告: 调用 '挂断' 动作，但没有活动的控制器。")
                    continue
                controller.hangup()
                controller = None  # 控制器在hangup内部被销毁
                logger.info("测试流程因 '挂断' 动作而结束。")
                break  # 挂断后退出循环

            else:
                logger.warning(f"警告: 步骤 {step_order} 的未知动作 '{action_raw}'。已跳过。")
                continue

            # --- 验证步骤 (仅用于 '拨号' 和 '按键') ---
            if action in ["拨号", "按键"]:
                logger.info(f"动作执行后，等待 {wait_duration} 秒进行验证...")
                step_name = f"step_{step_order}_{action}_{action_value.replace('*', 'star')}"
                result = controller.record_and_verify(
                    expected_text=expected_value,
                    step_name=step_name,
                    duration=wait_duration
                )
                if not result:
                    all_steps_passed = False
                    logger.error(f"[失败] 步骤 {step_order} 验证失败。")
                else:
                    logger.info(f"[通过] 步骤 {step_order} 验证通过。")

    except Exception as e:
        logger.critical(f"\n[致命错误] 测试执行期间发生异常: {e}")
        logger.error(traceback.format_exc())
        all_steps_passed = False
    finally:
        if controller:
            logger.info("\n测试执行结束或失败。正在执行最终的清理工作。")
            controller.teardown()

    logger.info("\n" + "=" * 50)
    if all_steps_passed:
        logger.info("测试结果: [成功] 所有步骤都成功完成并通过验证。")
    else:
        logger.error("测试结果: [失败] 一个或多个步骤执行失败。")
    logger.info("=" * 50)


if __name__ == "__main__":
    main()