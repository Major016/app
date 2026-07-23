import poplib
import email
from email.header import decode_header
import re

# --- 1. 配置您的邮箱信息 ---
POP3_SERVER = 'pop.qiye.aliyun.com'
EMAIL_ACCOUNT = 'mayongzhi@lattebank.com'
EMAIL_PASSWORD = 'MQDODV1w8OQkpTX4'

# --- 2. 配置您要查找的邮件信息 ---
TARGET_SENDER = '数禾O系统'
TARGET_SUBJECT = '上海数禾信息科技有限公司-验证码'


def clean_html(html_text):
    """一个简单的函数，用于从HTML中去除标签，提取纯文本。"""
    if not html_text:
        return ""
    # 使用正则表达式移除HTML标签
    clean_r = re.compile('<.*?>')
    clean_text = re.sub(clean_r, '', html_text)
    # 移除HTML实体，如&nbsp;
    clean_text = clean_text.replace('&nbsp;', ' ')
    return clean_text


def get_email_verification_code():
    """
    登录邮箱，收取最新的验证码邮件并提取验证码。
    """
    server = None
    try:
        # --- 连接和登录部分保持不变 ---
        print(f"正在连接到服务器: {POP3_SERVER}...")
        server = poplib.POP3_SSL(POP3_SERVER, 995)
        print(f"正在使用账号 {EMAIL_ACCOUNT} 登录...")
        server.user(EMAIL_ACCOUNT)
        server.pass_(EMAIL_PASSWORD)
        print("登录成功！")

        msg_count, total_size = server.stat()
        print(f"邮箱中共有 {msg_count} 封邮件。")
        if msg_count == 0:
            return None

        for i in range(msg_count, 0, -1):
            print(f"\n--- 正在检查第 {i} 封邮件 ---")

            resp, lines, octets = server.retr(i)
            msg_content_bytes = b'\r\n'.join(lines)
            msg = email.message_from_bytes(msg_content_bytes)

            # --- 解析邮件头部分保持不变 ---
            subject = decode_header(msg['Subject'])[0][0]
            if isinstance(subject, bytes):
                subject = subject.decode('utf-8', 'ignore')
            print(f"邮件标题: {subject}")

            sender = decode_header(msg['From'])[0][0]
            if isinstance(sender, bytes):
                sender = sender.decode('utf-8', 'ignore')
            print(f"发件人: {sender}")

            if TARGET_SUBJECT in subject and TARGET_SENDER in sender:
                print(">>> 找到目标邮件！")
                body = ""
                # 遍历邮件的所有部分 (parts)
                for part in msg.walk():
                    if part.get_content_type() == 'text/html':
                        # 将Base64字符串解码成原始的HTML字节串
                        html_bytes = part.get_payload(decode=True)
                        if html_bytes:
                            # 获取编码格式并解码为Python字符串
                            charset = part.get_content_charset() or 'utf-8'
                            html_content = html_bytes.decode(charset, 'ignore')

                            # 从HTML中提取纯文本
                            body = clean_html(html_content)
                            print("邮件正文 (来自HTML):\n" + body.strip())
                            break  # 找到后就跳出循环

                if not body:
                    print("警告：未能在此邮件中找到HTML格式的正文。")
                    continue  # 继续检查下一封邮件

                # --- 提取验证码 ---
                # 使用正则表达式从清理后的文本中提取验证码
                match = re.search(r'验证码:\s*(\d{4,6})\b', body)

                if match:
                    verification_code = match.group(1)
                    print(f"\n✅ 成功提取到验证码: {verification_code}")
                    return verification_code
                else:
                    print("邮件正文中未找到匹配的验证码格式。")

        print("\n未在最近的邮件中找到目标验证碼邮件。")
        return None

    except poplib.error_proto as e:
        print(f"邮箱登录或操作失败: {e}")
        return None
    except Exception as e:
        print(f"发生未知错误: {e}")
        return None
    finally:
        if server and server.sock:
            server.quit()
            print("\n已与服务器断开连接。")


# --- 程序入口 ---
if __name__ == "__main__":
    # 记得替换成你的真实密码或授权码
    code = get_email_verification_code()
    if code:
        print(f"\n最终获取到的验证码是: {code}")
    else:
        print("\n未能获取到验证码。")