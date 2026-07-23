# 阿里云ASR语音识别配置指南

本文档详细说明如何配置阿里云ASR（Automatic Speech Recognition）实时语音识别服务。

## 🎯 概述

IVR自动化测试平台使用阿里云智能语音交互服务进行实时语音识别，通过WebSocket连接实现高精度的语音转文字功能。

## 📋 前置条件

1. **阿里云账号**: 需要有效的阿里云账号
2. **实名认证**: 账号需要完成实名认证
3. **服务开通**: 开通智能语音交互服务
4. **网络连接**: 确保服务器能访问阿里云ASR服务

## 🔧 配置步骤

### 步骤1：开通智能语音交互服务

1. 登录[阿里云控制台](https://ecs.console.aliyun.com/)
2. 搜索"智能语音交互"或直接访问[智能语音交互控制台](https://nls-portal.console.aliyun.com/)
3. 点击"立即开通"开通服务
4. 选择合适的计费方式（按量付费或资源包）

### 步骤2：创建项目并获取AppKey

1. 在智能语音交互控制台，点击"项目管理"
2. 点击"创建项目"
3. 填写项目信息：
   - **项目名称**: 如"IVR测试平台"
   - **项目描述**: 项目用途说明
   - **应用场景**: 选择"实时语音识别"
4. 创建成功后，记录项目的**AppKey**

### 步骤3：创建RAM用户并获取AccessKey

1. 访问[RAM控制台](https://ram.console.aliyun.com/)
2. 点击"用户" → "创建用户"
3. 填写用户信息：
   - **登录名称**: 如"ivr-asr-user"
   - **显示名称**: 如"IVR ASR用户"
   - **访问方式**: 勾选"编程访问"
4. 创建成功后，记录**AccessKey ID**和**AccessKey Secret**

### 步骤4：授予用户权限

1. 在RAM控制台，找到刚创建的用户
2. 点击"添加权限"
3. 选择权限策略：
   - **系统策略**: `AliyunNLSFullAccess`（智能语音交互完全访问权限）
   - 或者**自定义策略**（最小权限原则）：
   ```json
   {
     "Version": "1",
     "Statement": [
       {
         "Effect": "Allow",
         "Action": [
           "nls:CreateToken",
           "nls:Recognize"
         ],
         "Resource": "*"
       }
     ]
   }
   ```
4. 确认授权

### 步骤5：配置项目环境变量

在项目的`.env`文件中添加以下配置：

```bash
# 阿里云ASR配置
APPKEY=your-project-appkey-here
ACCESS_KEY_ID=your-access-key-id-here
ACCESS_KEY_SECRET=your-access-key-secret-here
```

## 🧪 测试配置

### 方法1：使用项目内置测试

```bash
# 进入项目目录
cd test_fairy/backend

# 运行ASR测试脚本
python -c "
from services.aliyun_asr_client import AliyunASRClient
from config.settings import settings

client = AliyunASRClient(
    appkey=settings.APPKEY,
    access_key_id=settings.ACCESS_KEY_ID,
    access_key_secret=settings.ACCESS_KEY_SECRET
)

# 测试token获取
try:
    client._refresh_token_if_needed()
    print('✅ ASR配置测试成功')
except Exception as e:
    print(f'❌ ASR配置测试失败: {e}')
"
```

### 方法2：使用curl测试网络连接

```bash
# 测试ASR网关连通性
curl -I https://nls-gateway.cn-shanghai.aliyuncs.com/

# 测试Token服务连通性
curl -X POST https://nls-meta.cn-shanghai.aliyuncs.com/
```

## 📊 服务规格和限制

### 支持的音频格式
- **采样率**: 8000Hz, 16000Hz
- **位深**: 16bit
- **声道**: 单声道(mono)
- **格式**: PCM WAV

### 服务限制
- **并发连接数**: 根据购买的资源包确定
- **单次识别时长**: 最长60秒
- **文件大小**: 最大10MB
- **网络延迟**: 建议<100ms

### 计费说明
- **按量付费**: 按识别时长计费，约0.006元/分钟
- **资源包**: 预付费模式，有一定优惠
- **免费额度**: 新用户有一定的免费试用额度

## 🔍 故障排除

### 常见错误及解决方案

#### 1. Token获取失败
**错误信息**: `Failed to get token`

**可能原因**:
- AccessKey配置错误
- 用户权限不足
- 网络连接问题

**解决方案**:
```bash
# 检查AccessKey配置
echo $ACCESS_KEY_ID
echo $ACCESS_KEY_SECRET

# 验证用户权限
# 登录RAM控制台检查用户是否有AliyunNLSFullAccess权限

# 测试网络连接
ping nls-meta.cn-shanghai.aliyuncs.com
```

#### 2. WebSocket连接失败
**错误信息**: `WebSocket connection failed`

**可能原因**:
- 防火墙阻止WebSocket连接
- Token过期
- 服务器网络问题

**解决方案**:
```bash
# 检查防火墙设置
sudo ufw status
sudo iptables -L

# 测试WebSocket连接
curl --include \
     --no-buffer \
     --header "Connection: Upgrade" \
     --header "Upgrade: websocket" \
     --header "Sec-WebSocket-Key: SGVsbG8sIHdvcmxkIQ==" \
     --header "Sec-WebSocket-Version: 13" \
     https://nls-gateway.cn-shanghai.aliyuncs.com/ws/v1
```

#### 3. 识别结果为空
**错误信息**: 返回空字符串或无结果

**可能原因**:
- 音频格式不支持
- 音频质量太差
- 音频内容为静音

**解决方案**:
```bash
# 检查音频文件格式
file your-audio-file.wav

# 使用ffmpeg转换音频格式
ffmpeg -i input.wav -ar 16000 -ac 1 -f wav output.wav

# 检查音频内容
ffplay your-audio-file.wav
```

#### 4. 权限被拒绝
**错误信息**: `Access denied` 或 `Forbidden`

**解决方案**:
1. 检查RAM用户权限设置
2. 确认AccessKey是否正确
3. 检查IP白名单设置（如果有）

## 🔧 高级配置

### 自定义识别参数

在`aliyun_asr_client.py`中可以调整以下参数：

```python
# 识别参数配置
recognition_params = {
    "enable_punctuation": True,           # 启用标点符号
    "enable_inverse_normalization": True, # 启用逆文本正则化
    "enable_voice_detection": True,       # 启用语音检测
    "max_sentence_silence": 800,          # 句子间最大静音时长(ms)
    "enable_words": False,                # 是否返回词级别时间戳
}
```

### 性能优化

1. **连接池**: 复用WebSocket连接
2. **Token缓存**: 缓存Token避免频繁获取
3. **异步处理**: 使用异步方式处理多个识别请求
4. **错误重试**: 实现自动重试机制

### 监控和日志

```python
# 启用详细日志
import logging
logging.getLogger('aliyun_asr_client').setLevel(logging.DEBUG)

# 监控识别性能
import time
start_time = time.time()
result = client.recognize(audio_file)
duration = time.time() - start_time
print(f"识别耗时: {duration:.2f}秒")
```

## 📞 技术支持

如果遇到配置问题：

1. **查看日志**: 检查`backend/logs/app.log`中的ASR相关日志
2. **官方文档**: [阿里云智能语音交互文档](https://help.aliyun.com/product/30413.html)
3. **技术支持**: 提交阿里云工单或联系技术支持
4. **社区支持**: 阿里云开发者社区

## 📈 最佳实践

1. **安全性**: 
   - 不要在代码中硬编码AccessKey
   - 使用环境变量或配置文件
   - 定期轮换AccessKey

2. **性能**:
   - 合理设置并发数
   - 使用连接池复用连接
   - 监控识别延迟和准确率

3. **成本控制**:
   - 根据实际需求选择合适的资源包
   - 监控使用量避免超额费用
   - 优化音频质量减少重复识别

4. **可靠性**:
   - 实现错误重试机制
   - 设置合理的超时时间
   - 准备降级方案

---

配置完成后，IVR自动化测试平台就可以使用阿里云ASR服务进行高精度的语音识别了！
