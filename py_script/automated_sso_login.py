import re
import time
import email
import string
import secrets
from datetime import datetime
from imapclient import IMAPClient
from email.utils import parsedate_to_datetime
from email.header import decode_header
from playwright.sync_api import sync_playwright

def get_verify_code_by_email_0(account: str, password: str) -> str:
    """使用IMAP从指定邮箱获取最新的验证码
    :param account: 邮箱账号，如 mayongzhi@lattebank.com
    :param password: 邮箱三方客户端安全密码，需要在邮箱中生成
    :return: 验证码
    """
    INTERVAL = 0
    with IMAPClient('imap.lattebank.com', use_uid=True, ssl=True) as client:
        try:
            client.login(account, password)
            print("邮箱登录成功，开始检查收件箱...")
        except Exception as e:
            print(f"邮箱登录失败: {e}")
            return None
        while True:
            try:
                client.select_folder('INBOX')
                unseen = client.search(['UNSEEN'])
                # 如果没有未读邮件，直接返回None
                if not unseen:
                    print("邮箱中无未读邮件，等待中...")
                    time.sleep(4)
                    INTERVAL += 1
                    if INTERVAL >= 5:  # 最多等待20秒
                        return None
                    continue

                # 从最新的邮件开始检查
                uid = unseen[-1]
                raw_message = client.fetch([uid], ['RFC822'])[uid][b'RFC822']
                msg = email.message_from_bytes(raw_message)

                # 获取邮件时间
                mail_time = parsedate_to_datetime(msg['Date'])
                print(f"邮件时间: {mail_time}")
                now = datetime.now(mail_time.tzinfo)
                if (now - mail_time).total_seconds() > 600:
                    client.add_flags(uid, [b'\\Seen'])  # 标记为已读
                    return None

                if msg.is_multipart():
                    for part in msg.walk():
                        if part.get_content_type() == "text/html" and "attachment" not in str(
                                part.get("Content-Disposition")):
                            body = part.get_payload(decode=True).decode(errors='ignore')
                            # 从邮件HTML正文中提取4位验证码
                            match = re.search(r'size="4" style="">?\s*(\d{4})', body)
                            if match:
                                verify_code = match.group(1)
                            if verify_code:
                                client.add_flags(uid, [b'\\Seen'])  # 标记为已读
                                return verify_code

                # 如果没找到，标记为已读并退出
                client.add_flags(uid, [b'\\Seen'])
                return None
            except Exception as e:
                print(f"收取邮件时发生错误: {e}")
                return None


def get_verify_code_by_email(account: str, password:  str) -> str:
    """使用IMAP从指定邮箱获取最新的验证码
    :param account: 邮箱账号，如 mayongzhi@lattebank.com
    :param password: 邮箱三方客户端安全密码，需要在邮箱中生成
    :return: 验证码
    """
    INTERVAL = 0
    with IMAPClient('imap.lattebank.com', use_uid=True, ssl=True) as client:
        try:
            client.login(account, password)
            print("邮箱登录成功，开始检查收件箱...")
        except Exception as e:
            print(f"邮箱登录失败: {e}")
            return None
        while True:
            try:
                time.sleep(4)
                INTERVAL += 1
                if INTERVAL >= 5:
                    return None
                # 检查收件箱
                client.select_folder('INBOX')
                # 获取最近3封邮件的UID
                all_uids = client.search(['ALL'])
                latest_uids = all_uids[-3:]
                # 遍历最新3封邮件
                for uid in reversed(latest_uids):
                    print(f"邮件: {uid}")
                    raw_message = client.fetch([uid], ['RFC822'])[uid][b'RFC822']
                    msg = email.message_from_bytes(raw_message)
                    # 获取邮件发件人
                    sender, charset = decode_header(msg['From'])[0]
                    if isinstance(sender, bytes):
                        sender = sender.decode(charset if charset else 'utf-8', 'ignore')
                    print(f"邮件发件人: {sender}")
                    if '数禾O系统' not in sender:
                        continue

                    #  获取邮件标题
                    subject, charset = decode_header(msg['Subject'])[0]
                    if isinstance(subject, bytes):
                        subject = subject.decode(charset if charset else 'utf-8', 'ignore')
                    print(f"邮件标题: {subject}")
                    if '上海数禾信息科技有限公司-验证码' not in subject:
                        continue

                    # 获取邮件时间
                    send_time = parsedate_to_datetime(msg['Date'])
                    print(f"发送时间: {send_time}")
                    now = datetime.now(send_time.tzinfo)
                    if (now - send_time).total_seconds() > 600:
                        continue

                    # 读取邮件正文
                    if msg.is_multipart():
                        for part in msg.walk():
                            if part.get_content_type() == "text/html" and "attachment" not in str(
                                    part.get("Content-Disposition")):
                                body = part.get_payload(decode=True).decode(errors='ignore')
                                # 从邮件HTML正文中提取4位验证码
                                match = re.search(r'size="4" style="">?\s*(\d{4})', body)
                                if match:
                                    verify_code = match.group(1)
                                    print(f"验证码: {verify_code}")
                                    return verify_code
            except Exception as e:
                print(f"收取邮件时发生错误: {e}")
                return None

def get_prod_token_with_playwright(account: str, password: str) -> str:
    """
    使用 Playwright 打开 Chrome 浏览器，模拟WEB页面登录并获取token。
    :param account: 邮箱账号，如 mayongzhi@lattebank.com
    :param password: 邮箱三方客户端安全密码，需要在邮箱中生成
    :return: token
    """
    def generate_nonce(length=6):
        """生成随机字符串用于URL参数"""
        alphabet = string.ascii_letters + string.digits
        return ''.join(secrets.choice(alphabet) for _ in range(length))

    url = f"https://sso.caijj.net/ssoui/#/login?redirect_uri=https%3A%2F%2Fsso.caijj.net%2Fssoui%2F%23%2Foidc%3Fresponse_type%3Did_token%26redirect_uri%3Dhttp%253A%252F%252Fmoka.dmz.prod.caijj.net%252Fidaasui%252F%2523%252Fkeycloak-login-callback%253Fredirect%253D%2526tenantIdOrCode%253Dshuhe%26nonce%3D{generate_nonce()}%26ddqrType%3Dfalse%26client_id%3Didaasprod%26tenantCode%3Dshuhe&tenantCode=shuhe"

    with sync_playwright() as p:
        # 启动 Chromium (Chrome) 浏览器，headless=False可以在调试时看到浏览器界面
        browser = p.chromium.launch(headless=False)
        # 启动 Firefox (Firefox) 浏览器
        # browser = p.firefox.launch(headless=False)
        context = browser.new_context()
        page = context.new_page()

        try:
            print(f"正在导航到: {url}")
            page.goto(url)
            page.screenshot(path="playwright_start.png")

            # Playwright的locator会自动等待元素出现，无需显式等待
            print("等待并点击 'EMAIL' 登录方式...")
            email_login_button = page.locator("div.icon-item.EMAIL")
            email_login_button.click()

            print("输入邮箱账号...")
            email_input = page.locator("#login_receiver")
            email_input.fill(account)

            print("点击 '获取验证码' 按钮...")
            # 使用 get_by_role 定位器，更符合用户行为，更稳定
            get_code_button = page.get_by_role("button", name="获取验证码")
            get_code_button.click()

            print("等待收取邮件验证码...")
            code_input = page.locator('//span[.//span[text()="验证码"]]/input')

            verify_code = None
            for _ in range(3):  # 最多尝试3次获取邮件
                code = get_verify_code_by_email(account, password)
                if code:
                    verify_code = code
                    print(f"成功获取到验证码: {verify_code}")
                    break
                else:
                    time.sleep(3)

            if not verify_code:
                raise Exception("超时，未能获取到邮件验证码！")

            print("输入验证码...")
            code_input.fill(verify_code)

            print("点击 '登 录' 按钮...")
            login_button = page.get_by_role("button", name="登 录")
            login_button.click()

            print("登录已提交，等待页面跳转...")

            # 等待登录成功后跳转到的页面出现特定元素，超时时间设置为30秒
            final_element = page.locator("#to-portal")
            final_element.wait_for(timeout=30000)

            print("登录成功，已跳转到目标页面！")
            print("当前 URL:", page.url)
            print("页面标题:", page.title())

            # 使用 page.evaluate 执行JS脚本，从localStorage获取X-TOKEN
            token = page.evaluate("() => window.localStorage.getItem('X-TOKEN')")
            print(f"成功从 Local Storage 获取到 Token: {token}")
            return token

        except Exception as e:
            print(f"自动化登录过程中发生错误: {e}")
            page.screenshot(path="playwright_error.png")  # 发生错误时截图，方便排查
            return None
        finally:
            # 确保浏览器被关闭
            print("正在关闭浏览器...")
            browser.close()


# --- 程序主入口 ---
if __name__ == "__main__":
    account = 'mayongzhi@lattebank.com'
    password = 'MQDODV1w8OQkpTX4'

    # verify_code = get_verify_code_by_email(account, password)
    # print(f"验证码为：{verify_code}")

    token = get_prod_token_with_playwright(account, password)
    if token:
        print("\n==============================================")
        print(f"🎉 自动化登录成功！获取到的Token为：\n{token}")
        print("==============================================")
        # 你可以在这里加入ping(token)等后续操作
    else:
        print("\n==============================================")
        print("💥 自动化登录失败。")
        print("==============================================")