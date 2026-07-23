import hashlib


def calculate_file_md5(file_path):
    """
    计算指定文件的 MD5 值。

    :param file_path: 文件的路径
    :return: 文件的 MD5 值（十六进制字符串）
    """
    md5_hash = hashlib.md5()

    with open(file_path, "rb") as file:
        # 分块读取文件，避免大文件占用过多内存
        chunk_size = 4096
        while chunk := file.read(chunk_size):
            md5_hash.update(chunk)

    return md5_hash.hexdigest()



def sss():
    try:
        for step in range(10):
            if step==5:
                return False

            # --- 资源管理：在需要时清理 ---
            if step==30:  # "2" 代表 "挂断"
                print("挂断")

        return True

    finally:
        print("✅ 测试完成")


if __name__ == "__main__":
    # file_path1 = "F:\\mayongzhi\\pythonProjects\\alibabacloud-nls-python-sdk-dev\\tests\\tts_mrcp_audio_output\\SUCCESS_task_004_20250710_134817_2.842s_请问您能否提供张三张三最新的手机号呢.wav"
    # file_path2 = "F:\\mayongzhi\\pythonProjects\\alibabacloud-nls-python-sdk-dev\\tests\\tts_mrcp_audio_output\\SUCCESS_task_004_20250710_134856_2.842s_请问您能否提供张三张三最新的手机号呢.wav"
    # md5_value1 = calculate_file_md5(file_path1)
    # md5_value2 = calculate_file_md5(file_path2)
    # print(f"MD5 值：{md5_value1}")
    # print(f"MD5 值：{md5_value2}")
    # print(sss())
    from datetime import datetime
    start_time = datetime.now()
    ss = int((datetime.now() - start_time).total_seconds())
    print(ss)