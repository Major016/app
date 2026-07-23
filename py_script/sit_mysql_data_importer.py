import mysql.connector

# 数据库连接信息
DB_CONFIG = {
    'host': 'cjjpublic.db.ali-bj-sit01.shuheo.net',
    'port': 3306,
    'user': 'sit_user_c736e30',
    'password': 'sit_user_c736e30_9753e5',
    'database': 'aicc'
}

def execute_sql_script(script_path, db_config):
    """
    连接数据库并执行指定的SQL脚本文件
    (已更新为更兼容的版本)
    """
    conn = None
    cursor = None
    try:
        print(f"\n#################### 准备执行SQL脚本: {script_path} ####################")
        # 读取SQL文件内容
        with open(script_path, 'r', encoding='utf-8') as f:
            # 将整个文件内容读取为一个单独的SQL命令
            sql_script = f.read()

        if not sql_script.strip():
            print("SQL脚本为空，无需执行。")
            return

        # 建立数据库连接
        print(f"正在连接到数据库: {db_config['host']}...")
        conn = mysql.connector.connect(**db_config)
        cursor = conn.cursor()
        print("数据库连接成功！")

        # 执行SQL脚本
        print("正在执行INSERT语句...")
        cursor.execute(sql_script)

        # 提交事务
        conn.commit()
        print(f"SQL脚本执行成功！影响行数: {cursor.rowcount}")

    except mysql.connector.Error as e:
        print(f"数据库错误: {e}")
        if conn:
            print("操作已回滚。")
            conn.rollback()
    except Exception as e:
        print(f"执行脚本时发生未知错误: {e}")
    finally:
        # 清理资源
        if cursor:
            cursor.close()
        if conn and conn.is_connected():
            conn.close()
            print("数据库连接已关闭。")

if __name__ == "__main__":
    export_file = 'prod_mysql_data_20250821162157.sql'
    # export_file = 'prod_mysq_data_20250821162747.sql'
    execute_sql_script(export_file, DB_CONFIG)