import ast, base64, csv, email, hashlib, hvac, io, json, math, os, oss2, pandas as pd, platform, pymysql, pyotp, pyperclip, random, re, redis, requests, secrets, string, subprocess, sys, tempfile, time
from datetime import datetime, timedelta
from openpyxl import load_workbook
from gremlin_python.driver import client
from imapclient import IMAPClient
from email.utils import parsedate_to_datetime
from email.header import decode_header
from playwright.sync_api import sync_playwright
from faker import Faker
fake = Faker('zh_CN')

base_url = 'http://openapi.api.huanbeiapi.com'

def run() -> None:
    """执行开始"""
    h_run_id, h_step_id, h_step_name = "2515448", None, None
    run_log(h_run_id, "START")

    """用例脚本"""
    try:
        
        ###===<step>===<配置数据库连接信息>===
        h_step_id, h_step_name = "2538", "配置数据库连接信息"
        config_datahub = {
                'host': 'cjjloan.db.ali-bj-sit01.shuheo.net',
                'user': 'shuhe_testin_dept',
                'password': 'sit_user_d1146cc_73dfbc',
                'port': 3306,
                'database': 'datahub'
        }
        config_ce = {
                'host': 'cjjloan.db.ali-bj-sit01.shuheo.net',
                'user': 'shuhe_testin_dept',
                'password': 'sit_user_d1146cc_73dfbc',
                'port': 3306,
                'database': 'collectionengine'
        }
        config_ares = {
                'host': 'cjjloan.db.ali-bj-sit01.shuheo.net',
                'user': 'shuhe_testin_dept',
                'password': 'sit_user_d1146cc_73dfbc',
                'port': 3306,
                'database': 'ares'
        }
        config_rs = {
            'host': 'ares.redis.ali-bj-sit01.shuheo.net',
            'port': 6379,
            'db': 0
        }
        config_ce_rs = {
            'host': 'redis01.redis.ali-bj-sit01.shuheo.net',
            'port': 6379,
            'db': 0
        }
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<统一数据前缀>===
        h_step_id, h_step_name = "2539", "统一数据前缀"
        prefix = 'auto13338'
        
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<租户>===
        h_step_id, h_step_name = "2541", "租户"
        tenant_code = 'shuhe'
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<入催案件数>===
        h_step_id, h_step_name = "2548", "入催案件数"
        case_count = 3000
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<入催兜底案件数>===
        h_step_id, h_step_name = "4774", "入催兜底案件数"
        doudi_case_count = 100
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<内催出催案件数>===
        h_step_id, h_step_name = "2604", "内催出催案件数"
        tel_out_case_count = 10
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<委外出催案件数>===
        h_step_id, h_step_name = "2621", "委外出催案件数"
        outer_out_case_count = 100
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<委外批次手别>===
        h_step_id, h_step_name = "2543", "委外批次手别"
        hand_level = '${批次手别}'
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<删除datahub数据>===
        h_step_id, h_step_name = "2856", "删除datahub数据"
        # 删除同步出催结果_collectionengine
        sql_list = [
            ("删除原出催信息", f"""
            DELETE FROM datahub.ads_app_collect_push_out_info_df WHERE batch_no=date_format(now(),'%Y%m%d001') or customer_no like '{prefix}_out_case_%';
            """),
            ("删除原客户信息", f"""
            DELETE FROM datahub.ads_app_collect_push_customer_info_df WHERE batch_no=date_format(now(),'%Y%m%d001') or customer_no like '{prefix}_%';
            """),
            ("删除原联系人信息", f"""
            DELETE FROM datahub.ads_app_collect_push_customer_contact_info_di WHERE batch_no=date_format(now(),'%Y%m%d001') or customer_no like '{prefix}_%';
            """),
            ("删除原订单信息", f"""
            DELETE FROM datahub.ads_app_collect_push_order_info_df WHERE batch_no=date_format(now(),'%Y%m%d001') or customer_no like '{prefix}_%';
            """),
            ("删除原规则码上限数据", f"""
            DELETE FROM datahub.ads_app_collect_today_rule_code_distribution_upper_limit_di WHERE batch_no=date_format(now(),'%Y%m%d001');
            """),    
            ("删除原催收数据产出完成标识", f"""
            DELETE FROM datahub.ads_app_collect_push_batch_result_df WHERE batch_no=date_format(now(),'%Y%m%d001');
            """),
            ("删除原模型分信息", f"""
            DELETE FROM datahub.ads_app_collect_push_user_cm_model_score_df WHERE batch_no=date_format(now(),'%Y%m%d001');
            """),
            ("删除原客户标签信息", f"""
            DELETE FROM datahub.ads_app_collect_push_customer_label_df WHERE batch_no=date_format(now(),'%Y%m%d001');
            """),
            ("删除原催收数据产出完成标识", f"""
            DELETE FROM datahub.ads_app_collect_push_model_label_result_df WHERE batch_no=date_format(now(),'%Y%m%d001');
            """)    
        ]
        result = batch_sql_executor(config_datahub, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<删除collectionengine数据>===
        h_step_id, h_step_name = "2848", "删除collectionengine数据"
        # 删除同步出催结果_collectionengine
        sql_list = [
            (f"删除batch_job_status",
             f"""
             delete from collectionengine.batch_job_status
             where batch_no=date_format(now(),'%Y%m%d001');
             """),
            (f"删除collection_case_info",
             f"""
             delete from collectionengine.collection_case_info
             where batch_no=date_format(now(),'%Y%m%d001');
             """),
            (f"删除collection_rule_code_intercept_record",
             f"""
             delete from collectionengine.collection_rule_code_intercept_record
             where batch_no=date_format(now(),'%Y%m%d001');
             """)
        ]
        result = batch_sql_executor(config_ce, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<清除策略分案规则码上限及分案计数缓存>===
        h_step_id, h_step_name = "4776", "清除策略分案规则码上限及分案计数缓存"
        redis_del_keys(config_ce_rs, 'collectionengine_rule_code_*')
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<删除ares数据mt>===
        h_step_id, h_step_name = "2853", "删除ares数据mt"
        sql_list = [
            (f"删除mt_batch_job_status",
             f"""
             delete from ares.mt_batch_job_status
             where batch_no=date_format(now(),'%Y%m%d001');
             """),
            (f"删除mt_out_collection_info",
             f"""
             delete from ares.mt_out_collection_info
             where batch_no=date_format(now(),'%Y%m%d001') or customer_no like '{prefix}_%';
             """),
            (f"删除mt_contact_info",
             f"""
             delete from ares.mt_contact_info
             where batch_no=date_format(now(),'%Y%m%d001') or customer_no like '{prefix}_%';
             """),
            (f"删除mt_cust_info",
             f"""
             delete from ares.mt_cust_info
             where batch_no=date_format(now(),'%Y%m%d001') or customer_no like '{prefix}_%';
             """),
            (f"删除mt_case_result_info",
             f"""
             delete from ares.mt_case_result_info
             where batch_no=date_format(now(),'%Y%m%d001') or customer_no like '{prefix}_%';
             """),
            (f"删除mt_order_info",
             f"""
             delete from ares.mt_order_info
             where batch_no=date_format(now(),'%Y%m%d001') or customer_no like '{prefix}_%';
             """)
        ]
        result = batch_sql_executor(config_ares, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<删除ares数据plc>===
        h_step_id, h_step_name = "2855", "删除ares数据plc"
        sql_list = [
            (f"删除plc_batch_job_status",
             f"""
             delete from ares.plc_batch_job_status
             where batch_no=date_format(now(),'%Y%m%d001') and tenant_code='{tenant_code}';
             """),
            (f"删除plc_batch_job_status_child",
             f"""
             delete from ares.plc_batch_job_status_child
             where batch_no=date_format(now(),'%Y%m%d001') and tenant_code='{tenant_code}';
             """),     
            (f"删除日批运行日志表",
             f"""
             delete from ares.plc_day_job_log
             where batch_no=date_format(now(),'%Y%m%d001') and job_name not like 'TENANT_%';;
             """),
            (f"删除plc_personal_contact",
             f"""
             delete from ares.plc_personal_contact
             where batch_no=date_format(now(),'%Y%m%d001') or case_number like '{prefix}_%';
             """),
            (f"删除plc_case_info",
             f"""
             delete from ares.plc_case_info
             where batch_number=date_format(now(),'%Y%m%d001') or case_number like '{prefix}_%';
             """),
            (f"删除plc_case_result_info",
             f"""
             delete from ares.plc_case_result_info
             where batch_no=date_format(now(),'%Y%m%d001') or customer_no like '{prefix}_%';
             """),
            (f"删除plc_loan_info",
             f"""
             delete from ares.plc_loan_info
             where batch_no=date_format(now(),'%Y%m%d001') or case_number like '{prefix}_%';
             """),
            (f"删除plc_rule_code_info",
             f"""
             delete from ares.plc_rule_code_info
             where case_number like '{prefix}_%';
             """),
            (f"删除plc_strategy_code_info",
             f"""
             delete from ares.plc_strategy_code_info
             where case_number like '{prefix}_%';
             """),
            (f"停用租户全部规则码", 
             f"""
             update plc_rule_code set status ='DISABLED' where tenant_code='{tenant_code}';
             """)
        ]
        result = batch_sql_executor(config_ares, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<删除ares分案数据>===
        h_step_id, h_step_name = "2849", "删除ares分案数据"
        sql_list = [
        	("删除分案记录", f"delete from plc_case_info_record where case_number like '{prefix}_%';"),
        	("删除分案流水", f"delete from plc_case_turn_record where case_number like '{prefix}_%';"),
        	("删除电催分案结果明细", f"delete from plc_allot_result_detail where case_number like '{prefix}_%';"),
        	("删除月度累计分案金额记录", f"delete from plc_month_allocated_rec where rule_code like '{prefix}_%';"),
        	("删除AI转入转出流水", f"delete from plc_ai_case_turn_record where case_number like '{prefix}_%';"),
        
        	("删除委外分案结果明细", f"delete from plc_out_allot_result where case_number like '{prefix}_%';"),
        	("删除委外批次", f"delete from plc_out_source_batch_record where company_code like 'AUTO_OUTER_COMPANY_%';"),
        	("删除委外客户", f"delete from plc_out_source_customer where case_number like '{prefix}_%';"),
        	("删除委外推送客户信息", f"delete from plc_out_source_ftp_customer_info where customer_no like '{prefix}_%';"),
        	("删除委外推送订单信息表", f"delete from plc_out_source_ftp_order_info where customer_no like '{prefix}_%';"),
        	
        	("删除规则码分案任务", f"delete from plc_task_log where id in(select distinct(task_id) from plc_collection_detail where rule_code like 'AUTO_%' or real_name like 'AUTO_%');"),
        	("删除催收资源明细", f"delete from plc_collection_detail where rule_code like 'AUTO_%' or real_name like 'AUTO_%';")
        ]
        result = batch_sql_executor(config_ares, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<ares新建存量待出催案件>===
        h_step_id, h_step_name = "2600", "ares新建存量待出催案件"
        sql_list = [
            ("插入电催案件", f"""
            INSERT INTO ares.plc_case_info (uid, allocated_status, batch_number, case_number, total_limit, total_unpaid_amount, total_overdue_amount, total_unpaid_principal, total_overdue_principal, limit_rate, history_max_overdue_amount, history_max_overdue_period_days, due_date, last_repayment_time, overdue_status, collection_all_count, collection_m2_count, current_schedule_total_amount, overdue_days, customer_name, customer_nation, education_degree, customer_city, id_card, outsource_id, outsource_name, entrust_date, over_date, today_money, rule_code, rule_name, rule_category, collection_status, stop_over_date, created_at, updated_at, lately_followup_time, phone_code, followup_status, outer_sign, entrust_end_date, pre_out_source_id, out_source_code, strategy_code, stop_collection_status, stop_expire_date, pre_out_source_name, api_customer, api_channel_list, new_flag, stop_expiration_date, order_type, lately_login_time, recommend_score, tenant_code)
            SELECT uuid(), 'ALLOCATED', date_format(date_add(curdate(), interval -1 month),'%Y%m%d001'), concat('{prefix}_out_case_',LPAD(id,10,'0')), 10000.000000, 7327.360000, 100000.000000, 6193.920000, 0.000000, 0.619392, 1004.570000, 1, date_add(curdate(), interval -3 month), now(), '0', 0, 0, 1004.570000, -7, concat('自动化', id), '汉', '本科', '上海市', NULL, NULL, NULL, NULL, NULL, NULL, 'TEL_OUT_RULE_CODE', '电催出催规则码', 'TEL', '入催', NULL, now(), now(), now(), 'NOAS', 'NO', 0, NULL, NULL, NULL, 'strategy_test', 'NO', NULL, NULL, NULL, NULL, 'new_flag', NULL, 'F', NULL, -1, '{tenant_code}'
            FROM ares.plc_case_info where rule_category='TEL' LIMIT {tel_out_case_count};
            """),
            ("插入委外案件", f"""
            INSERT INTO ares.plc_case_info (uid, allocated_status, batch_number, case_number, total_limit, total_unpaid_amount, total_overdue_amount, total_unpaid_principal, total_overdue_principal, limit_rate, history_max_overdue_amount, history_max_overdue_period_days, due_date, last_repayment_time, overdue_status, collection_all_count, collection_m2_count, current_schedule_total_amount, overdue_days, customer_name, customer_nation, education_degree, customer_city, id_card, outsource_id, outsource_name, entrust_date, over_date, today_money, rule_code, rule_name, rule_category, collection_status, stop_over_date, created_at, updated_at, lately_followup_time, phone_code, followup_status, outer_sign, entrust_end_date, pre_out_source_id, out_source_code, strategy_code, stop_collection_status, stop_expire_date, pre_out_source_name, api_customer, api_channel_list, new_flag, stop_expiration_date, order_type, lately_login_time, recommend_score, tenant_code)
            SELECT uuid(), 'ALLOCATED', date_format(date_add(curdate(), interval -1 month),'%Y%m%d001'), concat('{prefix}_out_case_',LPAD(id,10,'0')), 10000.000000, 7327.360000, 100000.000000, 6193.920000, 0.000000, 0.619392, 1004.570000, 1, date_add(curdate(), interval -3 month), now(), '0', 0, 0, 1004.570000, -7, concat('自动化', id), '汉', '本科', '上海市', NULL, 67, '外包公司M', date_add(curdate(), interval -1 day), NULL, NULL, 'OUTER_OUT_RULE_CODE', '委外出催规则码', 'OUTER', '入催', NULL, now(), now(), now(), 'NOAS', 'NO', 0, date_add(curdate(), interval 1 month), NULL, '外包公司M', 'strategy_test', 'NO', NULL, NULL, NULL, NULL, 'new_flag', NULL, 'F', NULL, -1, '{tenant_code}'
            FROM ares.plc_case_info where rule_category='OUTER' LIMIT {outer_out_case_count};
            """)
        ]
        result = batch_sql_executor(config_ares, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<ares新建存量待出催案件_分案记录>===
        h_step_id, h_step_name = "2601", "ares新建存量待出催案件_分案记录"
        sql_list = [
            ("插入电催案件分案记录", f"""
            INSERT INTO ares.plc_case_info_record (case_number, current_collector_id, current_collector_real_name, current_collector_code, current_dept_id, dept_code, case_expire_date, assist_collector_id, assist_collector_real_name, assist_dept_id, assist_dept_code, assist_case_expire_date, distribute_time, rule_code, rule_category, operator_id, operator_real_name, created_at, updated_at, dept_name, assist_dept_name, batch_no, hand_level, order_count, ptp_code, ptp_updated_at, handwork_code, last_inbound_time, tenant_code, source) 
            SELECT case_number, 1156, '张晶', '202202091849', 1, '00000000', date_add(curdate(), interval 1 month), 2133, '马思羽', 1, '00000000', date_add(curdate(), interval 1 month), now(), 'TEL_OUT_RULE_CODE', 'TEL', 1161, '马永志', now(), now(), '阿瑞斯作业管理系统', '阿瑞斯作业管理系统', NULL, NULL, NULL, 'normal', NULL, NULL, NULL, '{tenant_code}', NULL
            FROM ares.plc_case_info where case_number like '{prefix}_out_case_%' and rule_category='TEL';
            """),
            ("插入委外案件分案记录", f"""
            INSERT INTO ares.plc_case_info_record (case_number, current_collector_id, current_collector_real_name, current_collector_code, current_dept_id, dept_code, case_expire_date, assist_collector_id, assist_collector_real_name, assist_dept_id, assist_dept_code, assist_case_expire_date, distribute_time, rule_code, rule_category, operator_id, operator_real_name, created_at, updated_at, dept_name, assist_dept_name, batch_no, hand_level, order_count, ptp_code, ptp_updated_at, handwork_code, last_inbound_time, tenant_code, source) 
            SELECT case_number, 1097, '张荣芝0', '202112310001', 124, '00000000_jYHkglqN', NULL, NULL, NULL, NULL, NULL, NULL, now(), 'OUTER_OUT_RULE_CODE', 'OUTER', 1097, '张荣芝0', now(), now(), '委外公司-zrz-1', NULL, concat('外包公司M_collectionHand_M3', date_format(now(),'%Y%m%d'), LPAD(id,6,'0')), 'collectionHand_M3', 0, 'normal', NULL, date_format(now(),'%Y%m%d_M3'), NULL, '{tenant_code}', NULL
            FROM ares.plc_case_info where case_number like '{prefix}_out_case_%' and rule_category='OUTER';
            """)
        ]
        result = batch_sql_executor(config_ares, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<ares新建存量待出催案件_分案流水>===
        h_step_id, h_step_name = "2602", "ares新建存量待出催案件_分案流水"
        sql_list = [
            ("插入电催主催分案流水", f"""
            INSERT INTO ares.plc_case_turn_record (case_number, case_turn_time, current_collector_id, current_collector_name, dept_id, dept_name, turn_goal, turn_type, turn_property, leave_due_date, rule_code, operator_id, operator_real_name, created_at, updated_at, case_turn_in_time) 
            SELECT case_number, now(), 1156, '张晶', 1, '阿瑞斯作业管理系统', 'SHIFT_TO', 'MANUAL', 'MAJOR', date_add(curdate(), interval 1 month), rule_code, 1161, '马永志', now(), now(), now()
            FROM ares.plc_case_info where case_number like '{prefix}_out_case_%' and rule_category='TEL';
            """),
            ("插入电催协催分案流水", f"""
            INSERT INTO ares.plc_case_turn_record (case_number, case_turn_time, current_collector_id, current_collector_name, dept_id, dept_name, turn_goal, turn_type, turn_property, leave_due_date, rule_code, operator_id, operator_real_name, created_at, updated_at, case_turn_in_time) 
            SELECT case_number, now(), 2133, '马思羽', 1, '阿瑞斯作业管理系统', 'SHIFT_TO', 'MANUAL', 'ASSIST', date_add(curdate(), interval 1 month), rule_code, 1161, '马永志', now(), now(), now()
            FROM ares.plc_case_info where case_number like '{prefix}_out_case_%' and rule_category='TEL';
            """),
            ("插入委外机构分案流水", f"""    
            INSERT INTO ares.plc_case_turn_record (case_number, case_turn_time, current_collector_id, current_collector_name, dept_id, dept_name, turn_goal, turn_type, turn_property, leave_due_date, rule_code, operator_id, operator_real_name, created_at, updated_at, case_turn_in_time) 
            SELECT case_number, now(), null, null, 124, '委外公司-zrz-1', 'SHIFT_TO', 'OUTER_PASS', 'MAJOR', date_add(curdate(), interval 1 month), rule_code, 1161, '马永志', now(), now(), now()
            FROM ares.plc_case_info where case_number like '{prefix}_out_case_%' and rule_category='OUTER';
            """),
            ("插入委外经办分案流水", f"""
            INSERT INTO ares.plc_case_turn_record (case_number, case_turn_time, current_collector_id, current_collector_name, dept_id, dept_name, turn_goal, turn_type, turn_property, leave_due_date, rule_code, operator_id, operator_real_name, created_at, updated_at, case_turn_in_time) 
            SELECT case_number, now(), 1097, '张荣芝0', 124, '委外公司-zrz-1', 'SHIFT_TO', 'MANUAL', 'MAJOR', date_add(curdate(), interval 1 month), rule_code, 1161, '马永志', now(), now(), now()
            FROM ares.plc_case_info where case_number like '{prefix}_out_case_%' and rule_category='OUTER';
            """)
        ]
        result = batch_sql_executor(config_ares, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<ares新建存量待出催案件_委外客户信息>===
        h_step_id, h_step_name = "2593", "ares新建存量待出催案件_委外客户信息"
        sql_list = [
            ("插入委外客户信息记录", f"""    
            INSERT INTO ares.plc_out_source_customer (batch_no, uid, customer_name, case_number, order_count, total_unpaid_amount, total_overdue_amount, overdue_days, overdue_status, reality_recycle_date, customer_status, rule_code, rule_name, rule_category, entrust_start_date, entrust_end_date, company_name, company_code, hand_level, manual_flag, approval_at, created_at, created_id, created_real_name, updated_at, updated_id, updated_real_name, dept_id, tenant_code) 
            SELECT r.batch_no, c.uid, c.customer_name, c.case_number, r.order_count, c.total_unpaid_amount, c.total_overdue_amount, c.overdue_days, c.overdue_status, NULL, 'IN_THE_OUTSOURCING', c.rule_code, c.rule_name, c.rule_category, curdate(), date_add(curdate(), interval 1 month), c.outsource_name, c.out_source_code, r.hand_level, r.handwork_code, curdate(), now(), 1161, '马永志', now(), 1161, '马永志', 124, '{tenant_code}'
            FROM plc_case_info c left join plc_case_info_record r on c.case_number=r.case_number
            where c.case_number like '{prefix}_out_case_%' and c.rule_category='OUTER';
            """)
        ]
        result = batch_sql_executor(config_ares, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<ares新建存量待出催案件_订单>===
        h_step_id, h_step_name = "2599", "ares新建存量待出催案件_订单"
        sql_list = [
            ("新建订单1(已出催)", f"""
            INSERT INTO plc_loan_info (loan_no, case_number, account_no, overdue_days, batch_no, account_limit, order_status, overdue_status, crt_time, due_date, account_type, order_type, order_principle, last_repayment_time, fund_channel, loan_card_bank, loan_card_no, total_stage, min_overdue_stage, is_special_fund, order_amount, over_date, collection_status, created_at, updated_at, order_channel, api_uid, data_tag, tenant_code)
            SELECT concat('CL_01_',LPAD(@row_number:=@row_number + 1,10,'0')), case_number, NULL, overdue_days, batch_number, NULL, 'EXCEED', '1', '2024-01-01 09:00:00', '2024-04-01', NULL, 'BALANCE_TRANSFER', 761.616900, '2024-04-01 09:00:00', 'HAIER(HAIER)', '中国银行', '6221217006224206508', 15, 12, 'Y', 76161.690000, '2024-05-01 00:00:00', '出催', now(), now(), NULL, NULL, NULL, tenant_code from plc_case_info, (SELECT @row_number := 0) AS init where case_number like '{prefix}_out_case_%';
            """),
            ("新建订单2(未出催)", f"""
            INSERT INTO plc_loan_info (loan_no, case_number, account_no, overdue_days, batch_no, account_limit, order_status, overdue_status, crt_time, due_date, account_type, order_type, order_principle, last_repayment_time, fund_channel, loan_card_bank, loan_card_no, total_stage, min_overdue_stage, is_special_fund, order_amount, over_date, collection_status, created_at, updated_at, order_channel, api_uid, data_tag, tenant_code)
            SELECT concat('CL_02_',LPAD(@row_number:=@row_number + 1,10,'0')), case_number, NULL, overdue_days, batch_number, NULL, 'EXCEED', '1', '2024-04-01 09:00:00', '2024-07-01', NULL, 'BALANCE_TRANSFER', 761.616900, '2024-07-01 09:00:00', 'HAIER(HAIER)', '中国银行', '6221217006224206508', 15, 12, 'Y', 76161.690000, NULL, '入催', now(), now(), NULL, NULL, NULL, tenant_code from plc_case_info, (SELECT @row_number := 0) AS init where case_number like '{prefix}_out_case_%';
            """),
            ("新建订单3(未出催)", f"""
            INSERT INTO plc_loan_info (loan_no, case_number, account_no, overdue_days, batch_no, account_limit, order_status, overdue_status, crt_time, due_date, account_type, order_type, order_principle, last_repayment_time, fund_channel, loan_card_bank, loan_card_no, total_stage, min_overdue_stage, is_special_fund, order_amount, over_date, collection_status, created_at, updated_at, order_channel, api_uid, data_tag, tenant_code)
            SELECT concat('CL_03_',LPAD(@row_number:=@row_number + 1,10,'0')), case_number, NULL, overdue_days, batch_number, NULL, 'EXCEED', '1', '2024-07-01 09:00:00', '2024-10-01', NULL, 'BALANCE_TRANSFER', 761.616900, '2024-10-01 09:00:00', 'HAIER(HAIER)', '中国银行', '6221217006224206508', 15, 12, 'Y', 76161.690000, NULL, '入催', now(), now(), NULL, NULL, NULL, tenant_code from plc_case_info, (SELECT @row_number := 0) AS init where case_number like '{prefix}_out_case_%';
            """)
        ]
        result = batch_sql_executor(config_ares, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<datahub新建出催信息>===
        h_step_id, h_step_name = "2603", "datahub新建出催信息"
        # 构造sql
        sql0 = f"select loan_no, case_number from plc_loan_info where case_number like '{prefix}_out_case_%';"
        result = sql_executor(config_ares, sql0)
        if not result[0]:
            raise ValueError(f"【获取待出催订单号及案件号】：失败, 数据查询异常")
        insert_sql_list = []
        sql = "INSERT INTO datahub.ads_app_collect_push_out_info_df (order_no, customer_no, out_date, batch_no, rcd_tim, ds, etl_crt_tim, etl_upd_tim) VALUES\n"
        for row in result[1]:
            values = f"('{row['loan_no']}', '{row['case_number']}', date_format(date_add(curdate(), interval -1 day),'%Y-%m-%d 00:00:00'), date_format(now(),'%Y%m%d001'), now(), date_format(date_add(curdate(), interval -1 day),'%Y%m%d'), now(), now())"
            insert_sql_list.append(values)
        sql += ",\n".join(insert_sql_list) + ";"
        # 执行sql    
        sql_list = [
            ("插入新出催信息", sql)
        ]
        result = batch_sql_executor(config_datahub, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<datahub新建客户信息>===
        h_step_id, h_step_name = "2544", "datahub新建客户信息"
        # sql_list = [
        #     ("插入新客户信息", f"""
        #     INSERT INTO datahub.ads_app_collect_push_customer_info_df (uid, customer_no, customer_name, customer_nation, education_degree, customer_city, total_limit, total_unpaid_amount, total_overdue_amount, total_unpaid_principal, total_overdue_principal, current_schedule_total_amount, limit_rate, history_max_overdue_amount, history_max_overdue_days, overdue_status, overdue_days, due_date, last_repayment_time, collection_all_count, collection_m2_count, batch_no, rcd_tim, ds, etl_crt_tim, etl_upd_tim, api_channel_list, api_customer, order_type) 
        #     SELECT uuid(),concat('{prefix}_case_',LPAD(etl_id,10,'0')), concat('自动化', etl_id), '汉', '本科', '上海市', 5000000, round(3000000+rand()*100000,0), round(400000+rand()*10000,0), round(2000000+rand()*100000,0), round(350000+rand()*10000,0), round(150000+rand()*10000,0), round(rand()+0.1,6), round(400000+rand()*10000,0), round(rand()*100,0), floor(rand() * 8), round(rand()*10,0), curdate(), now(), 0, 0, date_format(now(),'%Y%m%d001'), now(), date_format(date_add(curdate(), interval -1 day),'%Y%m%d'), now(), now(), 'HB', concat('API_', round(rand()*100,0)), 'B'
        #     FROM datahub.ads_app_collect_push_customer_info_df LIMIT {case_count};
        #     """)
        # ]
        # result = batch_sql_executor(config_datahub, sql_list)
        # if not result[0]['result']:
        #     raise ValueError(f"【{h_step_name}】：失败, {result}")
        
        sql = "INSERT INTO datahub.ads_app_collect_push_customer_info_df (uid, customer_no, customer_name, customer_nation, education_degree, customer_city, total_limit, total_unpaid_amount, total_overdue_amount, total_unpaid_principal, total_overdue_principal, current_schedule_total_amount, limit_rate, history_max_overdue_amount, history_max_overdue_days, overdue_status, overdue_days, due_date, last_repayment_time, collection_all_count, collection_m2_count, batch_no, rcd_tim, ds, etl_crt_tim, etl_upd_tim, api_channel_list, api_customer, order_type) VALUES\n"
        insert_sql_list = []
        for i in range(case_count):
            values = f"(uuid(),concat('{prefix}_case_',LPAD({i},10,'0')), concat('自动化', {i}), '汉', '本科', '上海市', 5000000, round(3000000+rand()*100000,0), round(400000+rand()*10000,0), round(2000000+rand()*100000,0), round(350000+rand()*10000,0), round(150000+rand()*10000,0), round(rand()+0.1,6), round(400000+rand()*10000,0), round(rand()*100,0), floor(rand() * 8), round(rand()*10,0), curdate(), now(), 0, 0, date_format(now(),'%Y%m%d001'), now(), date_format(date_add(curdate(), interval -1 day),'%Y%m%d'), now(), now(), 'HB', concat('API_', round(rand()*100,0)), 'B')"
            insert_sql_list.append(values)
        sql += ",\n".join(insert_sql_list) + ";"
        result = sql_executor(config_ares, sql)
        if not result[0]:
        	raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<datahub新建联系人信息>===
        h_step_id, h_step_name = "2545", "datahub新建联系人信息"
        sql_list = [
            ("插入本人(注册号码)", f"""
            INSERT INTO datahub.ads_app_collect_push_customer_contact_info_di (uid, customer_no, customer_name, contact_relation, contact_name, contact_value, social_relation, `type`, batch_no, rcd_tim, ds, etl_crt_tim, etl_upd_tim) 
            SELECT uid, customer_no, customer_name, '本人(注册号码)', customer_name, CONCAT('137', LPAD(FLOOR(RAND() * 99999999), 8, '0')),  '本人', 'n', batch_no, rcd_tim, ds, now(), now()
            FROM datahub.ads_app_collect_push_customer_info_df WHERE customer_no like '{prefix}_case_%' and batch_no=date_format(now(),'%Y%m%d001');
            """),
            ("插入紧急联系人", f"""
            INSERT INTO datahub.ads_app_collect_push_customer_contact_info_di (uid, customer_no, customer_name, contact_relation, contact_name, contact_value, social_relation, `type`, batch_no, rcd_tim, ds, etl_crt_tim, etl_upd_tim) 
            SELECT uid, customer_no, customer_name, '紧急联系人', customer_name, CONCAT('138', LPAD(FLOOR(RAND() * 99999999), 8, '0')),  '家人', 'n', batch_no, rcd_tim, ds, now(), now()
            FROM datahub.ads_app_collect_push_customer_info_df WHERE customer_no like '{prefix}_case_%' and batch_no=date_format(now(),'%Y%m%d001');
            """),
            ("插入一般联系人", f"""
            INSERT INTO datahub.ads_app_collect_push_customer_contact_info_di (uid, customer_no, customer_name, contact_relation, contact_name, contact_value, social_relation, `type`, batch_no, rcd_tim, ds, etl_crt_tim, etl_upd_tim) 
            SELECT uid, customer_no, customer_name, '一般联系人', customer_name, CONCAT('139', LPAD(FLOOR(RAND() * 99999999), 8, '0')),  '朋友', 'n', batch_no, rcd_tim, ds, now(), now()
            FROM datahub.ads_app_collect_push_customer_info_df WHERE customer_no like '{prefix}_case_%' and batch_no=date_format(now(),'%Y%m%d001');
            """)
        ]
        result = batch_sql_executor(config_datahub, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<datahub新建订单信息>===
        h_step_id, h_step_name = "2546", "datahub新建订单信息"
        sql_list = [
            ("插入订单1", f"""
            INSERT INTO datahub.ads_app_collect_push_order_info_df (order_no, customer_no, account_no, account_limit, order_status, overdue_status, overdue_days, crt_time, due_date, account_type, order_type, last_repayment_time, fund_channel, loan_card_bank, loan_card_no, order_principle, is_special_fund, total_stage, min_overdue_stage, batch_no, rcd_tim, ds, etl_crt_tim, etl_upd_tim, order_channel, api_uid, data_tag) 
            SELECT concat('BT_01_',LPAD(@row_number:=@row_number + 1,10,'0')), customer_no, concat('{prefix}_ac_01_',LPAD(etl_id,10,'0')), total_limit, 'EXCEED', overdue_status, overdue_days, now(), due_date, '2001', 'BALANCE_TRANSFER', now(), 'FOCUS_LOAN(FOCUS_LOAN)', '平安银行', concat('****',floor(rand()*100+800)), round(400000+rand()*10000,0), 'N', 12, 5, batch_no, rcd_tim, ds, now(), now(), 'HB', 'api01', 'data_01'
            FROM datahub.ads_app_collect_push_customer_info_df, (SELECT @row_number := 0) AS init WHERE customer_no like '{prefix}_case_%' and batch_no=date_format(now(),'%Y%m%d001');
            """),
            ("插入订单2", f"""
            INSERT INTO datahub.ads_app_collect_push_order_info_df (order_no, customer_no, account_no, account_limit, order_status, overdue_status, overdue_days, crt_time, due_date, account_type, order_type, last_repayment_time, fund_channel, loan_card_bank, loan_card_no, order_principle, is_special_fund, total_stage, min_overdue_stage, batch_no, rcd_tim, ds, etl_crt_tim, etl_upd_tim, order_channel, api_uid, data_tag) 
            SELECT concat('BT_02_',LPAD(@row_number:=@row_number + 1,10,'0')), customer_no, concat('{prefix}_ac_02_',LPAD(etl_id,10,'0')), total_limit, 'LENDING', overdue_status, overdue_days, now(), due_date, '2001', 'BALANCE_TRANSFER', now(), 'FOCUS_LOAN(FOCUS_LOAN)', '平安银行', concat('****',floor(rand()*100+800)), round(400000+rand()*10000,0), 'N', 12, 6, batch_no, rcd_tim, ds, now(), now(), 'HB', 'api01', 'data_01'
            FROM datahub.ads_app_collect_push_customer_info_df, (SELECT @row_number := 0) AS init WHERE customer_no like '{prefix}_case_%' and batch_no=date_format(now(),'%Y%m%d001');
            """),
            ("插入订单3", f"""
            INSERT INTO datahub.ads_app_collect_push_order_info_df (order_no, customer_no, account_no, account_limit, order_status, overdue_status, overdue_days, crt_time, due_date, account_type, order_type, last_repayment_time, fund_channel, loan_card_bank, loan_card_no, order_principle, is_special_fund, total_stage, min_overdue_stage, batch_no, rcd_tim, ds, etl_crt_tim, etl_upd_tim, order_channel, api_uid, data_tag) 
            SELECT concat('BT_03_',LPAD(@row_number:=@row_number + 1,10,'0')), customer_no, concat('{prefix}_ac_03_',LPAD(etl_id,10,'0')), total_limit, 'SOLD', overdue_status, overdue_days, now(), due_date, '2001', 'BALANCE_TRANSFER', now(), 'FOCUS_LOAN(FOCUS_LOAN)', '平安银行', concat('****',floor(rand()*100+800)), round(400000+rand()*10000,0), 'N', 12, 7, batch_no, rcd_tim, ds, now(), now(), 'HB', 'api01', 'data_01'
            FROM datahub.ads_app_collect_push_customer_info_df, (SELECT @row_number := 0) AS init WHERE customer_no like '{prefix}_case_%' and batch_no=date_format(now(),'%Y%m%d001');
            """)
        ]
        result = batch_sql_executor(config_datahub, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<datahub新建规则码上限数据>===
        h_step_id, h_step_name = "4762", "datahub新建规则码上限数据"
        # 获取各规则码所属案件数
        sql = f"select count(*) as case_count from datahub.ads_app_collect_push_customer_info_df where batch_no=date_format(now(),'%Y%m%d001') and mid(uid,8,1) in('0','1','2','3');"
        result = sql_executor(config_datahub, sql)
        if not result[0]:
            raise ValueError(f"【获取 AUTO_TEL_RULE_CODE_001 规则码所属案件数】：失败, 数据查询异常, {result}")
        else:
            AUTO_TEL_RULE_CODE_001 = result[1][0]['case_count'] - doudi_case_count
        
        sql = f"select count(*) as case_count from datahub.ads_app_collect_push_customer_info_df where batch_no=date_format(now(),'%Y%m%d001') and mid(uid,8,1) in('4','5','6','7');"
        result = sql_executor(config_datahub, sql)
        if not result[0]:
            raise ValueError(f"【获取 AUTO_TEL_RULE_CODE_002 规则码所属案件数】：失败, 数据查询异常, {result}")
        else:
            AUTO_TEL_RULE_CODE_002 = result[1][0]['case_count']
        sql = f"select count(*) as case_count from datahub.ads_app_collect_push_customer_info_df where batch_no=date_format(now(),'%Y%m%d001') and mid(uid,8,1) in('8','9','a','b');"
        result = sql_executor(config_datahub, sql)
        if not result[0]:
            raise ValueError(f"【获取 AUTO_OUTER_RULE_CODE_001 规则码所属案件数】：失败, 数据查询异常, {result}")
        else:
            AUTO_OUTER_RULE_CODE_001 = result[1][0]['case_count'] + 1
        # 构造规则码上限数据
        sql = f"""
            INSERT INTO datahub.ads_app_collect_today_rule_code_distribution_upper_limit_di (batch_no, rcd_tim, rule_code, upper_limit, replace_rule_code, created_at, updated_at) VALUES
            (date_format(now(),'%Y%m%d001'), now(), 'AUTO_TEL_RULE_CODE_001', {AUTO_TEL_RULE_CODE_001}, 'AUTO_DOUDI_001', now(), now()),
            (date_format(now(),'%Y%m%d001'), now(), 'AUTO_TEL_RULE_CODE_002', {AUTO_TEL_RULE_CODE_002}, 'AUTO_DOUDI_002', now(), now()),
            (date_format(now(),'%Y%m%d001'), now(), 'AUTO_OUTER_RULE_CODE_001', {AUTO_OUTER_RULE_CODE_001}, 'AUTO_DOUDI_003', now(), now()); 
        """
        result = sql_executor(config_datahub, sql)
        if not result[0]:
            raise ValueError(f"【构造规则码上限数据】：失败, 数据查询异常, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<datahub催收数据产出完成标识>===
        h_step_id, h_step_name = "2547", "datahub催收数据产出完成标识"
        sql_list = [
            ("插入新催收数据产出完成标识", f"""
            INSERT INTO datahub.ads_app_collect_push_batch_result_df (batch_no, batch_status, rcd_tim, ds, etl_crt_tim, etl_upd_tim)
            VALUES(date_format(now(),'%Y%m%d001'), '1', now(), date_format(now(),'%Y%m%d'), now(), now());
            """)
        ]
        result = batch_sql_executor(config_datahub, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<ares新建存量待更新客户信息>===
        h_step_id, h_step_name = "4758", "ares新建存量待更新客户信息"
        # 构造sql
        sql0 = f"select customer_no from datahub.ads_app_collect_push_customer_info_df where batch_no=date_format(now(),'%Y%m%d001') and mid(uid,8,1)='1';"
        result = sql_executor(config_datahub, sql0)
        if not result[0]:
            raise ValueError(f"【获取入催案件号】：失败, 数据查询异常")
        insert_sql_list = []
        sql = "INSERT INTO ares.plc_case_info (uid, allocated_status, batch_number, case_number, total_limit, total_unpaid_amount, total_overdue_amount, total_unpaid_principal, total_overdue_principal, limit_rate, history_max_overdue_amount, history_max_overdue_period_days, due_date, last_repayment_time, overdue_status, collection_all_count, collection_m2_count, current_schedule_total_amount, overdue_days, customer_name, customer_nation, education_degree, customer_city, id_card, outsource_id, outsource_name, entrust_date, over_date, today_money, rule_code, rule_name, rule_category, collection_status, stop_over_date, created_at, updated_at, lately_followup_time, phone_code, followup_status, outer_sign, entrust_end_date, pre_out_source_id, out_source_code, strategy_code, stop_collection_status, stop_expire_date, pre_out_source_name, api_customer, api_channel_list, new_flag, stop_expiration_date, order_type, lately_login_time, recommend_score, tenant_code) VALUES\n"
        for row in result[1]:
            values = f"(uuid(), 'TO_BE_DISTRIBUTED', date_format(date_add(curdate(), interval -3 day),'%Y%m%d001'), '{row['customer_no']}', 10700.000000, 12668.840000, 0.000000, 10700.000000, 0.000000, 1.000000, 0.000000, 0, '2021-07-23', '2021-06-20 18:00:06', '0', 3, 3, 1055.740000, -7, '*新进', '满', '专科', '沈阳市', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '出催', NULL, '2023-05-04 11:24:01', '2024-09-29 09:32:36', NULL, NULL, 'NO', 0, NULL, NULL, NULL, NULL, 'NO', NULL, NULL, 'xxx', 'xxx', NULL, NULL, 'F', NULL, -1, 'shuhe2')"
            insert_sql_list.append(values)
        sql += ",\n".join(insert_sql_list) + ";"
        # 执行sql    
        sql_list = [
            ("插入存量案件信息", sql)
        ]
        result = batch_sql_executor(config_ares, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<ares新建存量待更新联系人信息>===
        h_step_id, h_step_name = "4760", "ares新建存量待更新联系人信息"
        # 构造sql
        sql0 = f"select customer_no, contact_value, contact_relation from datahub.ads_app_collect_push_customer_contact_info_di where batch_no=date_format(now(),'%Y%m%d001') and etl_id mod 8 = 0;"
        result = sql_executor(config_datahub, sql0)
        if not result[0]:
            raise ValueError(f"【获取入催联系人信息】：失败, 数据查询异常")
        insert_sql_list = []
        sql = "INSERT INTO ares.plc_personal_contact (sync_flag, cont_name, pause_phone, pause_phone_date, pause_phone_due_date, pause_sms, pause_sms_date, pause_sms_due_date, case_number, phone_type, customer_name, cont_value, social_relation, contact_relation, batch_no, `type`, lately_contact_time, lately_answer_time, phone_code, created_at, updated_at, operator_id, operator_real_name, relation_score, relation_loan_stt, relation_type, source, source_scene, contact_service_id, phn_system_phone_type, show_strategy_flag) VALUES\n"
        for row in result[1]:
            values = f"(NULL, '李白xxx', NULL, NULL, NULL, NULL, NULL, NULL, '{row['customer_no']}', 'MOBILE2', '李白xxx', '{row['contact_value']}', '配偶', '{row['contact_relation']}', date_format(date_add(curdate(), interval -3 day),'%Y%m%d001'), 'd', NULL, NULL, NULL, '2024-01-09 18:39:35', '2024-01-09 18:39:35', 0, 'system', 0.000000, NULL, NULL, 'ori_sys2', 'ORIGIN_SOURCE_SCENE2', NULL, NULL, 1)"
            insert_sql_list.append(values)
        sql += ",\n".join(insert_sql_list) + ";"
        # 执行sql    
        sql_list = [
            ("插入存量联系人信息", sql)
        ]
        result = batch_sql_executor(config_ares, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<ares新建存量待更新订单信息>===
        h_step_id, h_step_name = "4761", "ares新建存量待更新订单信息"
        # 构造sql
        sql0 = f"select order_no, customer_no, account_no, crt_time, account_type, order_type, fund_channel, loan_card_bank, loan_card_no, is_special_fund, api_uid from datahub.ads_app_collect_push_order_info_df where batch_no=date_format(now(),'%Y%m%d001') and etl_id mod 8 = 0;"
        result = sql_executor(config_datahub, sql0)
        if not result[0]:
            raise ValueError(f"【获取入催订单信息】：失败, 数据查询异常")
        insert_sql_list = []
        sql = "INSERT INTO ares.plc_loan_info (loan_no, case_number, account_no, overdue_days, batch_no, account_limit, order_status, overdue_status, crt_time, due_date, account_type, order_type, order_principle, last_repayment_time, fund_channel, loan_card_bank, loan_card_no, total_stage, min_overdue_stage, is_special_fund, order_amount, over_date, collection_status, created_at, updated_at, order_channel, api_uid, data_tag, tenant_code) VALUES\n"
        for row in result[1]:
            values = f"('{row['order_no']}', '{row['customer_no']}', '{row['account_no']}', 226, date_format(date_add(curdate(), interval -3 day),'%Y%m%d001'), 807.634800, 'LENDINGX', '7', '{row['crt_time']}', '2020-04-12', '{row['account_type']}', '{row['order_type']}', 439.554600, '2021-12-17 13:49:04', '{row['fund_channel']}', '{row['loan_card_bank']}', '{row['loan_card_no']}', 24, 3, '{row['is_special_fund']}', 43955.460000, NULL, '出催', '2021-12-17 14:05:00', '2021-12-17 14:05:00', 'HBX', '{row['api_uid']}', 'dataxx', '{tenant_code}')"
            insert_sql_list.append(values)
        sql += ",\n".join(insert_sql_list) + ";"
        # 执行sql    
        sql_list = [
            ("插入存量订单信息", sql)
        ]
        result = batch_sql_executor(config_ares, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<ares新建存量待回收电催案件>===
        h_step_id, h_step_name = "4839", "ares新建存量待回收电催案件"
        # 提取uid第8位为0的案件，以作为存量待回收的电催案件
        sql0 = f"select uid, customer_no from datahub.ads_app_collect_push_customer_info_df where batch_no=date_format(now(),'%Y%m%d001') and mid(uid,8,1)='0';"
        result = sql_executor(config_datahub, sql0)
        if not result[0]:
            raise ValueError(f"【获取入催案件号】：失败, 数据查询异常")
        # 构造plc_case_info插入sql
        insert_sql_list = []
        sql = "INSERT INTO ares.plc_case_info (uid, allocated_status, batch_number, case_number, total_limit, total_unpaid_amount, total_overdue_amount, total_unpaid_principal, total_overdue_principal, limit_rate, history_max_overdue_amount, history_max_overdue_period_days, due_date, last_repayment_time, overdue_status, collection_all_count, collection_m2_count, current_schedule_total_amount, overdue_days, customer_name, customer_nation, education_degree, customer_city, id_card, outsource_id, outsource_name, entrust_date, over_date, today_money, rule_code, rule_name, rule_category, collection_status, stop_over_date, created_at, updated_at, lately_followup_time, phone_code, followup_status, outer_sign, entrust_end_date, pre_out_source_id, out_source_code, strategy_code, stop_collection_status, stop_expire_date, pre_out_source_name, api_customer, api_channel_list, new_flag, stop_expiration_date, order_type, lately_login_time, recommend_score, tenant_code) VALUES\n"
        for row in result[1]:
            values = f"('{row['uid']}', 'ALLOCATED', '20250319001', '{row['customer_no']}', 50000.000000, 30970.810000, 4076.830000, 20929.220000, 3534.110000, 0.666384, 4007.810000, 69, '2025-03-19', '2025-03-19 20:05:47', '1', 0, 0, 1591.800000, 0, '自动化5237', '汉', '本科', '上海市', NULL, NULL, NULL, NULL, NULL, NULL, 'TO_BE_RECYCLED_TEL', '待回收电催规则码', 'TEL', '入催', NULL, '2025-03-19 20:07:48', '2025-03-19 20:08:43', NULL, NULL, 'NO', 0, NULL, NULL, NULL, 'AUTO_TEL_STRATEGY_CODE_001', 'NO', NULL, NULL, 'API_51', 'HB', '新户', NULL, 'B', NULL, -1, '{tenant_code}')"
            insert_sql_list.append(values)
        sql += ",\n".join(insert_sql_list) + ";"
        # 执行plc_case_info插入sql
        sql_list = [
            ("插入存量电催已分配案件信息", sql)
        ]
        result2 = batch_sql_executor(config_ares, sql_list)
        if not result2[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result2[0]['data']}")
        
        # 构造plc_case_info_record插入sql
        insert_sql_list = []
        sql = "INSERT INTO ares.plc_case_info_record (case_number, current_collector_id, current_collector_real_name, current_collector_code, current_dept_id, dept_code, case_expire_date, assist_collector_id, assist_collector_real_name, assist_dept_id, assist_dept_code, assist_case_expire_date, distribute_time, rule_code, rule_category, operator_id, operator_real_name, created_at, updated_at, dept_name, assist_dept_name, batch_no, hand_level, order_count, ptp_code, ptp_updated_at, handwork_code, last_inbound_time, tenant_code, source) VALUES\n"
        for row in result[1]:
            values = f"('{row['customer_no']}', 123, '主催张三', 'zhangsan', 10720, '00000000_Vwq4L8OO_37tSV1y6', '2025-04-28', 456, '协催李四', 10720, '00000000_Vwq4L8OO_37tSV1y6', '2025-04-28', '2025-03-19 20:08:29', 'TO_BE_RECYCLED_TEL', 'TEL', 0, 'system', '2025-03-19 20:08:29', '2025-03-19 20:08:29', '入催链路自动化', '入催链路自动化', NULL, NULL, NULL, NULL, NULL, NULL, NULL, '{tenant_code}', NULL)"
            insert_sql_list.append(values)
        sql += ",\n".join(insert_sql_list) + ";"
        # 执行plc_case_info_record插入sql
        sql_list = [
            ("插入存量电催已分配案件-分案记录信息", sql)
        ]
        result2 = batch_sql_executor(config_ares, sql_list)
        if not result2[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result2[0]['data']}")
        
        # 构造plc_case_turn_record主催插入sql
        insert_sql_list = []
        sql = "INSERT INTO ares.plc_case_turn_record (case_number, case_turn_time, current_collector_id, current_collector_name, dept_id, dept_name, turn_goal, turn_type, turn_property, leave_due_date, rule_code, operator_id, operator_real_name, created_at, updated_at, case_turn_in_time) VALUES\n"
        for row in result[1]:
            values = f"('{row['customer_no']}', '2025-03-19 20:08:29', 123, '主催张三', 10720, '入催链路自动化', 'SHIFT_TO', 'AUTOMATIC', 'MAJOR', '2025-04-28', 'TO_BE_RECYCLED_TEL', 0, 'system', '2025-03-19 20:08:29', '2025-03-19 20:08:29', '2025-03-19 20:08:29')"
            insert_sql_list.append(values)
        sql += ",\n".join(insert_sql_list) + ";"
        # 执行plc_case_turn_record插入sql
        sql_list = [
            ("插入存量电催已分配案件-主催分案流水信息", sql)
        ]
        result2 = batch_sql_executor(config_ares, sql_list)
        if not result2[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result2[0]['data']}")
        
        # 构造plc_case_turn_record协催插入sql
        insert_sql_list = []
        sql = "INSERT INTO ares.plc_case_turn_record (case_number, case_turn_time, current_collector_id, current_collector_name, dept_id, dept_name, turn_goal, turn_type, turn_property, leave_due_date, rule_code, operator_id, operator_real_name, created_at, updated_at, case_turn_in_time) VALUES\n"
        for row in result[1]:
            values = f"('{row['customer_no']}', '2025-03-19 21:08:29', 456, '协催李四', 10720, '入催链路自动化', 'SHIFT_TO', 'AUTOMATIC', 'ASSIST', '2025-04-20', 'TO_BE_RECYCLED_TEL', 0, 'system', '2025-03-19 21:08:29', '2025-03-19 21:08:29', '2025-03-19 21:08:29')"
            insert_sql_list.append(values)
        sql += ",\n".join(insert_sql_list) + ";"
        # 执行plc_case_turn_record插入sql
        sql_list = [
            ("插入存量电催已分配案件-协催分案流水信息", sql)
        ]
        result2 = batch_sql_executor(config_ares, sql_list)
        if not result2[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result2[0]['data']}")
        
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<获取存量待回收电催案件数并传值>===
        h_step_id, h_step_name = "4843", "获取存量待回收电催案件数并传值"
        sql = f"""
            select count(*) as record_count
            from ares.plc_case_info
            where case_number like '{prefix}_%'
            and rule_code='TO_BE_RECYCLED_TEL'
            and allocated_status = 'ALLOCATED';
        """
        result = sql_executor(config_ares, sql)
        if result[0]:
        	record_count = result[1][0]['record_count']
        	set_transfer("存量待回收电催案件数", record_count)
        else:
        	raise ValueError(f"【{h_step_name}】：失败, 数据查询异常")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<ares新建存量待回收委外案件>===
        h_step_id, h_step_name = "4846", "ares新建存量待回收委外案件"
        # 提取uid第8位为8的案件，以作为存量待回收的委外案件
        sql0 = f"select uid, customer_no from datahub.ads_app_collect_push_customer_info_df where batch_no=date_format(now(),'%Y%m%d001') and mid(uid,8,1)='8';"
        result = sql_executor(config_datahub, sql0)
        if not result[0]:
            raise ValueError(f"【获取入催案件号】：失败, 数据查询异常")
        # 构造plc_case_info插入sql
        insert_sql_list = []
        sql = "INSERT INTO ares.plc_case_info (uid, allocated_status, batch_number, case_number, total_limit, total_unpaid_amount, total_overdue_amount, total_unpaid_principal, total_overdue_principal, limit_rate, history_max_overdue_amount, history_max_overdue_period_days, due_date, last_repayment_time, overdue_status, collection_all_count, collection_m2_count, current_schedule_total_amount, overdue_days, customer_name, customer_nation, education_degree, customer_city, id_card, outsource_id, outsource_name, entrust_date, over_date, today_money, rule_code, rule_name, rule_category, collection_status, stop_over_date, created_at, updated_at, lately_followup_time, phone_code, followup_status, outer_sign, entrust_end_date, pre_out_source_id, out_source_code, strategy_code, stop_collection_status, stop_expire_date, pre_out_source_name, api_customer, api_channel_list, new_flag, stop_expiration_date, order_type, lately_login_time, recommend_score, tenant_code) VALUES\n"
        for row in result[1]:
            values = f"('{row['uid']}', 'ALLOCATED', '20241017001', '{row['customer_no']}', 3.844154, 12.687912, 1.775172, 7.627198, 9.374368, 0.008684, 6.371059, 274, '2019-06-17', '2021-12-17 13:49:04', '6', 3, 3, 0.127752, 1, '李白450', '汉', '本科', '上海', NULL, 88, 'ToB外包公司Y', '2024-10-17', NULL, NULL, 'TO_BE_RECYCLED_OUTER', '待回收委外规则码', 'OUTER', '入催', NULL, '2024-10-17 17:37:59', '2025-03-12 17:45:50', NULL, NULL, 'NO', 1, '2024-10-31', NULL, 'ToB外包公司Y', 'strategy_test', 'NO', NULL, NULL, NULL, NULL, '新户', NULL, NULL, NULL, -1, '{tenant_code}')"
            insert_sql_list.append(values)
        sql += ",\n".join(insert_sql_list) + ";"
        # 执行plc_case_info插入sql
        sql_list = [
            ("插入存量委外已分配案件信息", sql)
        ]
        result2 = batch_sql_executor(config_ares, sql_list)
        if not result2[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result2[0]['data']}")
        
        # 构造plc_case_info_record插入sql
        insert_sql_list = []
        sql = "INSERT INTO ares.plc_case_info_record (case_number, current_collector_id, current_collector_real_name, current_collector_code, current_dept_id, dept_code, case_expire_date, assist_collector_id, assist_collector_real_name, assist_dept_id, assist_dept_code, assist_case_expire_date, distribute_time, rule_code, rule_category, operator_id, operator_real_name, created_at, updated_at, dept_name, assist_dept_name, batch_no, hand_level, order_count, ptp_code, ptp_updated_at, handwork_code, last_inbound_time, tenant_code, source) VALUES\n"
        for row in result[1]:
            values = f"('{row['customer_no']}', 126166, '爱上', '919783290', 45, '00000000_otgJynBp', NULL, 2133, '马思羽', 1, '00000000', '2024-10-31 00:00:00', '2025-03-12 17:45:50', 'TO_BE_RECYCLED_OUTER', 'OUTER', 2133, '马思羽', '2025-03-12 17:45:50', '2025-03-12 17:48:33', '委外001', '委外001', 'ToB外包公司Y_collectionHand_3_20241017_OUT8888_v2', 'collectionHand_3', 3, 'normal', NULL, '20241017_3手', NULL, '{tenant_code}', NULL)"
            insert_sql_list.append(values)
        sql += ",\n".join(insert_sql_list) + ";"
        # 执行plc_case_info_record插入sql
        sql_list = [
            ("插入存量委外已分配案件-分案记录信息", sql)
        ]
        result2 = batch_sql_executor(config_ares, sql_list)
        if not result2[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result2[0]['data']}")
        
        # 构造plc_case_turn_record机构插入sql
        insert_sql_list = []
        sql = "INSERT INTO ares.plc_case_turn_record (case_number, case_turn_time, current_collector_id, current_collector_name, dept_id, dept_name, turn_goal, turn_type, turn_property, leave_due_date, rule_code, operator_id, operator_real_name, created_at, updated_at, case_turn_in_time) VALUES\n"
        for row in result[1]:
            values = f"('{row['customer_no']}', '2024-10-17 17:53:33', NULL, NULL, 45, '委外001', 'SHIFT_TO', 'AUTO_OUTER', 'MAJOR', '2024-10-31', 'TO_BE_RECYCLED_OUTER', 0, 'system', '2024-10-17 17:53:33', '2024-10-17 17:53:33', '2024-10-17 17:53:33')"
            insert_sql_list.append(values)
        sql += ",\n".join(insert_sql_list) + ";"
        # 执行plc_case_turn_record插入sql
        sql_list = [
            ("插入存量委外已分配案件-机构分案流水信息", sql)
        ]
        result2 = batch_sql_executor(config_ares, sql_list)
        if not result2[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result2[0]['data']}")
        
        # 构造plc_case_turn_record主催插入sql
        insert_sql_list = []
        sql = "INSERT INTO ares.plc_case_turn_record (case_number, case_turn_time, current_collector_id, current_collector_name, dept_id, dept_name, turn_goal, turn_type, turn_property, leave_due_date, rule_code, operator_id, operator_real_name, created_at, updated_at, case_turn_in_time) VALUES\n"
        for row in result[1]:
            values = f"('{row['customer_no']}', '2025-03-12 17:45:50', 126166, '爱上', 45, '委外001', 'SHIFT_TO', 'MANUAL', 'MAJOR', '2024-10-31', 'TO_BE_RECYCLED_OUTER', 2133, '马思羽', '2025-03-12 17:45:50', '2025-03-12 17:45:50', '2025-03-12 17:45:50')"
            insert_sql_list.append(values)
        sql += ",\n".join(insert_sql_list) + ";"
        # 执行plc_case_turn_record插入sql
        sql_list = [
            ("插入存量委外已分配案件-主催分案流水信息", sql)
        ]
        result2 = batch_sql_executor(config_ares, sql_list)
        if not result2[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result2[0]['data']}")
        
        # 构造plc_case_turn_record协催插入sql
        insert_sql_list = []
        sql = "INSERT INTO ares.plc_case_turn_record (case_number, case_turn_time, current_collector_id, current_collector_name, dept_id, dept_name, turn_goal, turn_type, turn_property, leave_due_date, rule_code, operator_id, operator_real_name, created_at, updated_at, case_turn_in_time) VALUES\n"
        for row in result[1]:
            values = f"('{row['customer_no']}', '2025-03-12 17:48:33', 2133, '马思羽', 45, '委外001', 'SHIFT_TO', 'MANUAL', 'ASSIST', '2024-10-31', 'TO_BE_RECYCLED_OUTER', 2133, '马思羽', '2025-03-12 17:48:33', '2025-03-12 17:48:33', '2025-03-12 17:48:33')"
            insert_sql_list.append(values)
        sql += ",\n".join(insert_sql_list) + ";"
        # 执行plc_case_turn_record插入sql
        sql_list = [
            ("插入存量委外已分配案件-协催分案流水信息", sql)
        ]
        result2 = batch_sql_executor(config_ares, sql_list)
        if not result2[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result2[0]['data']}")
        
        # 构造plc_out_source_customer插入sql
        insert_sql_list = []
        sql = "INSERT INTO ares.plc_out_source_customer (batch_no, uid, customer_name, case_number, order_count, total_unpaid_amount, total_overdue_amount, overdue_days, overdue_status, reality_recycle_date, customer_status, rule_code, rule_name, rule_category, entrust_start_date, entrust_end_date, company_name, company_code, hand_level, manual_flag, approval_at, created_at, created_id, created_real_name, updated_at, updated_id, updated_real_name, dept_id, tenant_code) VALUES\n"
        for row in result[1]:
            values = f"('ToB外包公司Y_collectionHand_3_20241017_OUT8888_v2', '{row['uid']}', '李白450', '{row['customer_no']}', 3, 12.687912, 1.775172, 1, '6', NULL, 'IN_THE_OUTSOURCING', 'TO_BE_RECYCLED_OUTER', '待回收委外规则码', 'OUTER', '2024-10-17', '2024-10-31', 'ToB外包公司Y', 'ToB外包公司Y', 'collectionHand_3', '20241017_3手', '2024-10-17', '2024-10-17 17:53:33', 0, 'system', '2024-10-17 17:53:33', 0, 'system', 226, '{tenant_code}')"
            insert_sql_list.append(values)
        sql += ",\n".join(insert_sql_list) + ";"
        # 执行plc_case_turn_record插入sql
        sql_list = [
            ("插入存量委外已分配案件-委外客户信息", sql)
        ]
        result2 = batch_sql_executor(config_ares, sql_list)
        if not result2[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result2[0]['data']}")
        
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<获取存量待回收委外案件数并传值>===
        h_step_id, h_step_name = "4847", "获取存量待回收委外案件数并传值"
        sql = f"""
            select count(*) as record_count
            from ares.plc_case_info
            where case_number like '{prefix}_%'
            and rule_code='TO_BE_RECYCLED_OUTER'
            and allocated_status = 'ALLOCATED';
        """
        result = sql_executor(config_ares, sql)
        if result[0]:
        	record_count = result[1][0]['record_count']
        	set_transfer("存量待回收委外案件数", record_count)
        else:
        	raise ValueError(f"【{h_step_name}】：失败, 数据查询异常")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<ares新建存量待回收AI案件>===
        h_step_id, h_step_name = "4853", "ares新建存量待回收AI案件"
        # 提取uid第8位为c的案件，以作为存量待回收的AI案件
        sql0 = f"select uid, customer_no from datahub.ads_app_collect_push_customer_info_df where batch_no=date_format(now(),'%Y%m%d001') and mid(uid,8,1)='c';"
        result = sql_executor(config_datahub, sql0)
        if not result[0]:
            raise ValueError(f"【获取入催案件号】：失败, 数据查询异常")
        
        # 构造plc_case_info插入sql
        insert_sql_list = []
        sql = "INSERT INTO ares.plc_case_info (uid, allocated_status, batch_number, case_number, total_limit, total_unpaid_amount, total_overdue_amount, total_unpaid_principal, total_overdue_principal, limit_rate, history_max_overdue_amount, history_max_overdue_period_days, due_date, last_repayment_time, overdue_status, collection_all_count, collection_m2_count, current_schedule_total_amount, overdue_days, customer_name, customer_nation, education_degree, customer_city, id_card, outsource_id, outsource_name, entrust_date, over_date, today_money, rule_code, rule_name, rule_category, collection_status, stop_over_date, created_at, updated_at, lately_followup_time, phone_code, followup_status, outer_sign, entrust_end_date, pre_out_source_id, out_source_code, strategy_code, stop_collection_status, stop_expire_date, pre_out_source_name, api_customer, api_channel_list, new_flag, stop_expiration_date, order_type, lately_login_time, recommend_score, tenant_code) VALUES\n"
        for row in result[1]:
            values = f"('{row['uid']}', 'TO_BE_DISTRIBUTED', '20250319001', '{row['customer_no']}', 50000.000000, 30970.810000, 4076.830000, 20929.220000, 3534.110000, 0.666384, 4007.810000, 69, '2025-03-19', '2025-03-19 20:05:47', '1', 0, 0, 1591.800000, 0, '自动化5237', '汉', '本科', '上海市', NULL, NULL, NULL, NULL, NULL, NULL, 'TO_BE_RECYCLED_AI', '待回收AI规则码', 'AI', '入催', NULL, '2025-03-19 20:07:48', '2025-03-19 20:08:43', NULL, NULL, 'NO', 0, NULL, NULL, NULL, 'AUTO_TEL_STRATEGY_CODE_001', 'NO', NULL, NULL, 'API_51', 'HB', '新户', NULL, 'B', NULL, -1, '{tenant_code}')"
            insert_sql_list.append(values)
        sql += ",\n".join(insert_sql_list) + ";"
        # 执行plc_case_info插入sql
        sql_list = [
            ("插入存量AI待分配案件信息", sql)
        ]
        result2 = batch_sql_executor(config_ares, sql_list)
        if not result2[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result2[0]['data']}")
            
        # 构造plc_ai_case_turn_record插入sql
        insert_sql_list = []
        sql = "INSERT INTO ares.plc_ai_case_turn_record (case_number, case_turn_time, current_collector_id, current_collector_name, dept_id, dept_name, turn_goal, turn_type, turn_property, leave_due_date, rule_code, operator_id, operator_real_name, created_at, updated_at, case_turn_in_time) VALUES\n"
        for row in result[1]:
            values = f"('{row['customer_no']}', '2023-06-20 07:32:04', -999, 'AI', -999, 'AI', 'SHIFT_TO', 'AUTOMATIC', 'MAJOR', NULL, 'TO_BE_RECYCLED_AI', 0, 'system', '2023-06-24 16:09:20', '2024-01-09 19:24:07', '2023-06-20 07:32:04')"
            insert_sql_list.append(values)
        sql += ",\n".join(insert_sql_list) + ";"
        # 执行plc_ai_case_turn_record插入sql
        sql_list = [
            ("插入AI转入流水", sql)
        ]
        result2 = batch_sql_executor(config_ares, sql_list)
        if not result2[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result2[0]['data']}")
        
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<获取存量待回收AI案件数并传值>===
        h_step_id, h_step_name = "4854", "获取存量待回收AI案件数并传值"
        sql = f"""
            select count(*) as record_count
            from ares.plc_case_info
            where case_number like '{prefix}_%'
            and rule_code='TO_BE_RECYCLED_AI';
        """
        result = sql_executor(config_ares, sql)
        if result[0]:
        	record_count = result[1][0]['record_count']
        	set_transfer("存量待回收AI案件数", record_count)
        else:
        	raise ValueError(f"【{h_step_name}】：失败, 数据查询异常")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<datahub新建模型分信息>===
        h_step_id, h_step_name = "2605", "datahub新建模型分信息"
        sql_list = [
            ("插入md2_score", f"""
            INSERT INTO datahub.ads_app_collect_push_user_cm_model_score_df (uid, value, batch_no, remark, rcd_tim, ds, `key`, etl_crt_tim, etl_upd_tim) 
            SELECT uid, '8', batch_no, 'md2_score评分', now(), ds, 'md2_score', now(), now()
            FROM datahub.ads_app_collect_push_customer_info_df WHERE customer_no like '{prefix}_case_%' and batch_no=date_format(now(),'%Y%m%d001');
            """),
            ("插入md6_score", f"""
            INSERT INTO datahub.ads_app_collect_push_user_cm_model_score_df (uid, value, batch_no, remark, rcd_tim, ds, `key`, etl_crt_tim, etl_upd_tim) 
            SELECT uid, '8', batch_no, 'md6_score评分', now(), ds, 'md6_score', now(), now()
            FROM datahub.ads_app_collect_push_customer_info_df WHERE customer_no like '{prefix}_case_%' and batch_no=date_format(now(),'%Y%m%d001');
            """),
            ("插入md8_score", f"""
            INSERT INTO datahub.ads_app_collect_push_user_cm_model_score_df (uid, value, batch_no, remark, rcd_tim, ds, `key`, etl_crt_tim, etl_upd_tim) 
            SELECT uid, '8', batch_no, 'md8_score评分', now(), ds, 'md8_score', now(), now()
            FROM datahub.ads_app_collect_push_customer_info_df WHERE customer_no like '{prefix}_case_%' and batch_no=date_format(now(),'%Y%m%d001');
            """)
        ]
        result = batch_sql_executor(config_datahub, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<datahub新建客户标签信息>===
        h_step_id, h_step_name = "2607", "datahub新建客户标签信息"
        sql_list = [
            ("插入FL_TSCL", f"""
        	INSERT INTO datahub.ads_app_collect_push_customer_label_df (uid, value, batch_no, remark, rcd_tim, ds, `key`, etl_crt_tim, etl_upd_tim) 
        	SELECT uid, 'FL_TSCL', batch_no, '小贷标识', now(), ds, 'FL_TSCL',  now(), now()
        	FROM datahub.ads_app_collect_push_customer_info_df WHERE customer_no like '{prefix}_case_%' and batch_no=date_format(now(),'%Y%m%d001');
            """),
            ("插入blklst_risk", f"""
        	INSERT INTO datahub.ads_app_collect_push_customer_label_df (uid, value, batch_no, remark, rcd_tim, ds, `key`, etl_crt_tim, etl_upd_tim) 
        	SELECT uid, 'BLKLST_PLDR', batch_no, '黑名单标签', now(), ds, 'blklst_risk',  now(), now()
        	FROM datahub.ads_app_collect_push_customer_info_df WHERE customer_no like '{prefix}_case_%' and batch_no=date_format(now(),'%Y%m%d001');
            """),
            ("插入first_loan", f"""
        	INSERT INTO datahub.ads_app_collect_push_customer_label_df (uid, value, batch_no, remark, rcd_tim, ds, `key`, etl_crt_tim, etl_upd_tim) 
        	SELECT uid, 're_loan', batch_no, '是否首借复借', now(), ds, 'first_loan',  now(), now()
        	FROM datahub.ads_app_collect_push_customer_info_df WHERE customer_no like '{prefix}_case_%' and batch_no=date_format(now(),'%Y%m%d001');
            """)
        ]
        result = batch_sql_executor(config_datahub, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
        ###===<step>===<datahub模型标签数据产出完成标识>===
        h_step_id, h_step_name = "2606", "datahub模型标签数据产出完成标识"
        sql_list = [
            ("插入新催收数据产出完成标识", f"""
            INSERT INTO datahub.ads_app_collect_push_model_label_result_df (batch_no, batch_status, rcd_tim, ds, etl_crt_tim, etl_upd_tim, created_at, updated_at)
            VALUES(date_format(now(),'%Y%m%d001'), '1', now(), date_format(now(),'%Y%m%d'), now(), now(), now(), now());
            """)
        ]
        result = batch_sql_executor(config_datahub, sql_list)
        if not result[0]['result']:
            raise ValueError(f"【{h_step_name}】：失败, {result}")
        run_log(h_run_id, "SUCCESS", h_step_id, h_step_name)
        
    except Exception as ee:
        run_log(h_run_id, "FAILED", h_step_id, h_step_name, None, str(ee))
        return
        
    """执行完成"""
    run_log(h_run_id, "END")


def run_log(run_id, run_result, step_id=None, file_name=None, file_data=None, run_remark=None):
    """调用HTestAuto用例执行日志接口，完成执行日志（含附件）的上传与记录
    :param run_id: 用例执行轮次ID
    :param step_id: 测试模板步骤ID，当为空时后端会判断为当前用例执行完成
    :param run_result: 执行结果（START、SUCCESS、FAILED、END）
    :param file_name: 文件名称
    :param file_data: 文件二进制数据
    :param run_remark: 执行结果描述
    :return: 无
    """
    run_url = f'{base_url}/htestengine/web/run_log?r_c=SHUHE_SIT'
    run_params = {
        'runLogId': run_id,
        'stepId': step_id,
        'runResult': run_result,
        'runRemark': run_remark
    }
    try:
        reponse = requests.post(url=run_url, params=run_params, data=file_data)
        reponse.raise_for_status()
    except Exception as e:
        raise ValueError('Failed to send run log:' + str(e))


def output_to(run_id, step_id, output_type, output_name, output_data):
    """以打印或文件方式进行信息的输出
    :param run_id: 用例执行轮次ID
    :param step_id: 测试模板步骤ID
    :param output_type: 输出方式（枚举值：PRINT, FILE）
    :param output_name: 输出名称（文件名）
    :param output_data: 输出数据
    :return:
    """
    output_type = output_type.upper()
    run_url = f'{base_url}/htestengine/web/output_to?r_c=SHUHE_SIT'
    run_params = {
        'runLogId': run_id,
        'stepId': step_id,
        'outputType': output_type,
        'outputName': output_name
    }
    try:
        if output_type == 'FILE':
            reponse = requests.post(url=run_url, params=run_params, data=output_data)
        else:
            reponse = requests.post(url=run_url, params=run_params, data=str(output_data))
        reponse.raise_for_status()
    except Exception as e:
        raise ValueError('Failed to output to file:' + str(e))


def to_excel(data_records, data_name, data_file=None):
    """
    将给定的数据写入Excel文件中的指定工作表。
    参数:
    data_records: 要写入Excel的记录数据，通常是一个记录列表。
    data_name: 要写入数据的工作表名称。
    data_file: 可选参数，指定Excel文件的路径。如果未提供，则将Excel文件内容作为二进制数据返回。
    返回:
    如果未提供文件路径，返回Excel文件的二进制内容；否则返回文件路径。
    """
    try:        
        # 如果未提供文件路径，则创建一个BytesIO对象以保存Excel文件的二进制内容
        if data_file is None:
            from io import BytesIO
            output = BytesIO()
            # 使用pandas的ExcelWriter将数据写入BytesIO对象
            with pd.ExcelWriter(output, engine='openpyxl') as writer:
                df = pd.DataFrame(data_records)
                df.to_excel(writer, sheet_name=data_name, index=False)
            # 返回Excel文件的二进制内容
            return output.getvalue()
        else:
            # 使用pandas的ExcelWriter将数据写入指定的Excel文件
            with pd.ExcelWriter(data_file, engine='openpyxl') as writer:
                df = pd.DataFrame(data_records)
                df.to_excel(writer, sheet_name=data_name, index=False)
            # 返回文件路径
            return data_file
    except Exception as e:
        # 抛出异常
        raise ValueError(f"Failed to Excel: {e}")


def set_transfer(transfer_name, transfer_value):
    """调用HTestAuto设置传值接口，设置传值
    :param transfer_name: 传值名称
    :param transfer_value: 值
    :return: 无
    """
    run_url = f'{base_url}/htestengine/web/set_transfer?r_c=SHUHE_SIT'
    run_params = {
        'caseId': '13338',
        'transferName': transfer_name
    }
    try:
        reponse = requests.post(url=run_url, params=run_params, data=str(transfer_value))
    except Exception as e:
        raise ValueError('Failed to set transfer:' + str(e))


def get_transfer(transfer_name):
    """调用HTestAuto获取传值接口，获取传值
    :param transfer_name: 传值名称
    :return: 值
    """
    run_url = f'{base_url}/htestengine/web/get_transfer?r_c=SHUHE_SIT'
    run_params = {
        'caseId': '13338',
        'transferName': transfer_name
    }
    try:
        reponse = requests.post(url=run_url, params=run_params)
        reponse.raise_for_status()
        return reponse.text
    except Exception as e:
        raise ValueError('Failed to get transfer:' + str(e))


def assert_with_operator(a, b, operator):
    try:
        operator = operator.lower()
        if operator == '=' or operator == '==' or operator == '等于':
            return a == b
        elif operator == '!=' or operator == '<>' or operator == '不等于':
            return a != b
        elif operator == '>' or operator == '大于':
            return a > b
        elif operator == '>=' or operator == '大于等于':
            return a >= b
        elif operator == '<' or operator == '小于':
            return a < b
        elif operator == '<=' or operator == '小于等于':
            return a <= b
        elif operator == 'contains' or operator == '包含':
            return b in a
        elif operator == 'not_contains' or operator == '不包含':
            return b not in a
        elif operator == 'in' or operator == '在…之中':
            return a in [item.strip() for item in b.split(',') if item]
        elif operator == 'not_in' or operator == '不在…之中':
            return a not in [item.strip() for item in b.split(',') if item]
        elif operator == 'starts_with' or operator == '以…开头':
            return a.startswith(b)
        elif operator == 'not_starts_with' or operator == '不以…开头':
            return not a.startswith(b)
        elif operator == 'ends_with' or operator == '以…结尾':
            return a.endswith(b)
        elif operator == 'not_ends_with' or operator == '不以…结尾':
            return not a.endswith(b)
        elif operator == 'matches_regex' or operator == '正则匹配':
            return re.match(b, a)
        elif operator == 'not_matches_regex' or operator == '正则不匹配':
            return not re.match(b, a)
        else:
            raise ValueError(f'No such assert operator: {operator}')
    except Exception as e:
        raise ValueError(f'Failed to assert with operator: {str(e)}')


def start_job(uid, appName, jobName, shardingFlag, shardingTotal, externalData):
    """调用schedulerplus应用JOB启动接口，完成JOB的启动
    :param uid: 用户ID
    :param appName: 应用名
    :param jobName: JOB名
    :param shardingFlag: 是否分片
    :param shardingTotal: 分片数
    :param externalData: 附加参数
    """
    # 初始化参数
    try:
        if type(shardingFlag) != bool:
            shardingFlag = True if shardingFlag.lower() == 'true' else False
        if shardingFlag:
            if type(shardingTotal) != int:
                shardingTotal = int(shardingTotal)
        else:
            shardingTotal = 0
        if externalData.lower() == 'none' or externalData.startswith("${"):
            externalData = ''
    except Exception as e:
        raise ValueError(f'Failed to start job: Illegal parameter values for "shardingFlag" or "shardingTotal"')
    # 启动JOB
    try:
        url = 'http://schedulerplus.apps01.ali-bj-sit03.shuheo.net/schedulerplus/job/flow/addFlow?p_u=' + uid
        data = {
            'jobGroup': appName,
            'jobName': jobName,
            'executeType': 0,
            'shardingFlag': shardingFlag,
            'shardingTotal': shardingTotal,
            'externalData': externalData,
            'remark': '默认（开发、测试环境自动填入）',
            'dataSize': '<10w',
            'dataRate': '<5kb/s',
            'tester': uid,
            'checkerOrg': '05523f37-4d0c-4084-86ee-fc0c559956de',
            'checker': '刘芳',
            'jiraNo': 'REQ-123',
            'jiraName': 'REQ-123'
        }
        response = requests.post(url=url, json=data)
        # print(response.text)
        if response.status_code != 200:
            raise ValueError(f'Failed to start job: {response.text}')
    except Exception as e:
        raise ValueError(f'Failed to start job: {str(e)}')


def mock_service_on(app_name, api_name, rsp_name):
    """
    开启某个应用的某个接口的某个应答mock
    :param app_name: 应用名
    :param api_name: 接口名
    :param rsp_name: 应答场景名
    :return:
    :example: mock_service_on('collectionchannel', '/caseInfo/getForOutsource', '委外自动分案应答mock')
    """
    try:
        # 创建连接
        config = {
            'host': 'cjjarch.db.ali-bj-sit01.shuheo.net',
            'user': 'shuhe_testin_dept',
            'password': 'sit_user_d1146cc_73dfbc',
            'port': 3306,
            'database': 'mockservice',
            'charset': 'utf8mb4',
            'cursorclass': pymysql.cursors.DictCursor
        }
        connection = pymysql.connect(**config)
        # 创建游标
        cursor = connection.cursor()
        updated_flag = False
        sql = f"select switch_flag from standard_mock_application where app_name = '{app_name}';"
        cursor.execute(sql)
        result = cursor.fetchone()
        # 如果查询结果为空，则抛出错误
        if not result:
            raise ValueError(f"Mock service not found: {app_name}")
        if result['switch_flag'] != 1:
            updated_flag = True
            sql = f"update standard_mock_application set switch_flag = 1 where app_name = '{app_name}';"
            cursor.execute(sql)
        # 查询应用接口应答mock是否已开启，若未开启则实施开启操作
        sql = f"""
            select r.switch_flag from standard_mock_response r
            join standard_mock_interface i on i.id = r.interface_id
            join standard_mock_application a on a.id = i.application_id
            where a.app_name = '{app_name}'
            and (i.name = '{api_name}' or i.url ='{api_name}')
            and r.name = '{rsp_name}';
        """
        cursor.execute(sql)
        result = cursor.fetchone()
        # 如果查询结果为空，则抛出错误
        if not result:
            raise ValueError(f"Mock service not found: {app_name}、{api_name}、{rsp_name}")
        if result['switch_flag'] != 1:
            updated_flag = True
            sql = f"""
                update standard_mock_response r
                join standard_mock_interface i on i.id = r.interface_id
                join standard_mock_application a on a.id = i.application_id
                set r.switch_flag = 1
                where a.app_name = '{app_name}'
                and (i.name = '{api_name}' or i.url ='{api_name}')
                and r.name = '{rsp_name}';
            """
            cursor.execute(sql)
        # 如果进行了更新操作，则强制等待1分钟，以尽可能保证mock生效
        if updated_flag:
            connection.commit()
            time.sleep(60)
    except Exception as e:
        raise ValueError(f"Mock service unexpected error: {e}")
    finally:
        try:
            # 关闭游标
            cursor.close()
        except:
            pass
        try:
            # 关闭数据库连接
            connection.close()
        except:
            pass
        
def mock_service_off(app_name, api_name):
    """
    关闭某个应用的某个接口mock
    :param app_name: 应用名
    :param api_name: 接口名
    :return:
    :example: mock_service_off('collectionchannel', '/caseInfo/getForOutsource')
    """
    try:
        # 创建连接
        config = {
            'host': 'cjjarch.db.ali-bj-sit01.shuheo.net',
            'user': 'shuhe_testin_dept',
            'password': 'sit_user_d1146cc_73dfbc',
            'port': 3306,
            'database': 'mockservice',
            'charset': 'utf8mb4',
            'cursorclass': pymysql.cursors.DictCursor
        }
        connection = pymysql.connect(**config)
        # 创建游标
        cursor = connection.cursor()
        updated_flag = False
        # 查询应用接口下的全部应答mock是否均已关闭，若存在未关闭则实施关闭操作
        sql = f"""
            select count(r.id) as record_count from standard_mock_response r
            join standard_mock_interface i on i.id = r.interface_id
            join standard_mock_application a on a.id = i.application_id
            where a.app_name = '{app_name}'
            and (i.name = '{api_name}' or i.url ='{api_name}')
            and r.switch_flag = 1;
        """
        cursor.execute(sql)
        result = cursor.fetchone()
        # 如果查询结果为空，则抛出错误
        if not result:
            raise ValueError(f"Mock service not found: {app_name}、{api_name}")
        if result['record_count'] > 0:
            updated_flag = True
            sql = f"""
                update standard_mock_response r
                join standard_mock_interface i on i.id = r.interface_id
                join standard_mock_application a on a.id = i.application_id
                set r.switch_flag = 0
                where a.app_name = '{app_name}'
                and (i.name = '{api_name}' or i.url ='{api_name}');
            """
            cursor.execute(sql)
        # 如果进行了更新操作，则强制等待1分钟，以尽可能保证mock生效
        if updated_flag:
            connection.commit()
            time.sleep(60)
    except Exception as e:
        raise ValueError(f"Mock service unexpected error: {e}")
    finally:
        try:
            # 关闭游标
            cursor.close()
        except:
            pass
        try:
            # 关闭数据库连接
            connection.close()
        except:
            pass


def mock_service_switch(app_name, api_name, rsp_name, app_switch, rsp_switch):
    """
    开启/关闭某个应用的某个接口的某个应答mock
    :param app_name: 应用名
    :param api_name: 接口名
    :param rsp_name: 应答名
    :param app_switch: 应用开关：0-关闭, 1-开启
    :param rsp_switch: 应答开关：0-关闭, 1-开启
    :return:
    :example: mock_service_switch('collectionchannel', '/caseInfo/getForOutsource', '委外自动分案应答mock', 1, 0)
    """
    try:
        # 创建连接
        config = {
            'host': 'cjjarch.db.ali-bj-sit01.shuheo.net',
            'user': 'shuhe_testin_dept',
            'password': 'sit_user_d1146cc_73dfbc',
            'port': 3306,
            'database': 'mockservice',
            'charset': 'utf8mb4',
            'cursorclass': pymysql.cursors.DictCursor
        }
        connection = pymysql.connect(**config)
        # 创建游标
        cursor = connection.cursor()
        # 执行SQL语句开启/关闭应用mock
        sql = f"update standard_mock_application set switch_flag = {app_switch}, is_del=0  where app_name = '{app_name}';"
        cursor.execute(sql)
        # 执行SQL语句开启/关闭应用接口应答mock
        sql = f"""
            update standard_mock_response r
            join standard_mock_interface i on i.id = r.interface_id
            join standard_mock_application a on a.id = i.application_id
            set r.switch_flag = {rsp_switch}
            where a.app_name = '{app_name}'
            and i.name = '{api_name}'
            and r.name = '{rsp_name}';
        """
        cursor.execute(sql)
        connection.commit()
    except Exception as e:
        raise ValueError(f"Mock service unexpected error: {e}")
    finally:
        try:
            # 关闭游标
            cursor.close()
        except:
            pass
        try:
            # 关闭数据库连接
            connection.close()
        except:
            pass


def batch_sql_executor(config, sql_list):
    """
    批量执行多个 SQL 语句，并返回每个 SQL 语句的执行结果。
    :param config: 数据库连接配置信息
    :param sql_list: 包含多个 SQL 语句及其类型和名称的列表，格式为 [(name, sql)]
    :return: 包含每个 SQL 语句执行结果的字典列表，格式为 [{"name": name, "sql": sql, "result": result, "data": data}]
    """
    if not sql_list:
        return [{"name": None, "sql": None, "result": False, "data": "Error: Empty SQL list"}]
    results = []
    connection = None
    cursor = None
    try:
        # 添加字符集和游标类配置
        config['charset'] = 'utf8mb4'
        config['cursorclass'] = pymysql.cursors.DictCursor
        # 使用上下文管理器确保连接和游标正确关闭
        with pymysql.connect(**config) as connection:
            with connection.cursor() as cursor:
                connection.begin()
                for name, sql in sql_list:
                    try:
                        # 执行SQL语句
                        cursor.execute(sql)
                        if sql.strip().upper().startswith('SELECT'):
                            # result = cursor.fetchall()
                            # 流式读取大结果集
                            result = [row for row in cursor]
                            results.append({"name": name, "sql": sql, "result": True, "data": result})
                        elif sql.strip().upper().startswith('INSERT'):
                            last_row_id = cursor.lastrowid
                            results.append({"name": name, "sql": sql, "result": True, "data": last_row_id})
                        else:
                            row_count = cursor.rowcount
                            results.append({"name": name, "sql": sql, "result": True, "data": row_count})
                    except Exception as e:
                        results.append({"name": name, "sql": sql, "result": False, "data": f"Error: {str(e)}"})
                        connection.rollback()
                        break
                connection.commit()
    except Exception as e:
        results.clear()
        results.append({"name": None, "sql": None, "result": False, "data": f"Global Error: {str(e)}"})
    return results


def sql_executor(config, sql):
    """
    连接到MySQL数据库并执行SQL语句
    :param config: 数据库链接信息
    :param sql: 要执行的SQL语句
    :return: SELECT语句执行成功时返回True及查询结果，INSERT语句执行成功时返回True及插入的数据ID，其他语句执行成功时返回True及空字符串；所有类型语句执行失败时返回False及错误信息
    :example: result = mysql_executor(sql)
              print(result[0])
              print(result[1])
    """
    if sql is None or sql == "":
        return False, "Error: Empty SQL"
    results = ()
    connection = None
    cursor = None
    try:
        # 添加字符集和游标类配置
        config['charset'] = 'utf8mb4'
        config['cursorclass'] = pymysql.cursors.DictCursor
        # 使用上下文管理器确保连接和游标正确关闭
        with pymysql.connect(**config) as connection:
            with connection.cursor() as cursor:
                connection.begin()
                try:
                    # 执行SQL语句
                    cursor.execute(sql)
                    if sql.strip().upper().startswith('SELECT'):
                        # result = cursor.fetchall()
                        # 流式读取大结果集
                        result = [row for row in cursor]
                        # 返回True及查询结果
                        results = True, result
                    elif sql.strip().upper().startswith('INSERT'):
                        last_row_id = cursor.lastrowid
                        # 返回True及插入的数据id（若数据表有自增主键则返回自增主键值，否则返回0）
                        results = True, last_row_id
                    else:
                        row_count = cursor.rowcount
                        results = True, row_count
                except Exception as e:
                    # 返回False及错误信息
                    results = False, str(e)
                    connection.rollback()
                connection.commit()
    except Exception as e:
        # 返回False及错误信息
        results = False, str(e)
    return results    

def compare_sql_results(config1, sql1, config2, sql2):
    """
    比较两个SQL查询结果是否一致（注意查询的字段名可以不同，但查询的字段顺序一定要一致，同时查询数据顺序也要一致）
    :param config1: 第一个数据源的配置信息
    :param sql1: 第一个SQL查询语句
    :param config2: 第一个数据源的配置信息
    :param sql2: 第一个SQL查询语句
    :return: 如果查询结果一致，返回空；如果查询结果不一致，返回具体的差异信息。
    """
    # 执行第一个SQL查询
    result1 = sql_executor(config1, sql1)
    if not result1[0]:
        raise ValueError(f"数据源1查询异常：{result1}")
    # 执行第二个SQL查询
    result2 = sql_executor(config2, sql2)
    if not result2[0]:
        raise ValueError(f"数据源2查询异常：{result2}")
    # 提取查询结果
    rows1 = result1[1]
    rows2 = result2[1]

    # 获取列名
    columns1 = rows1[0].keys() if rows1 else []
    columns2 = rows2[0].keys() if rows2 else []

    # 比较记录数
    if len(rows1) != len(rows2):
        raise ValueError(f"查询结果记录数不一致：数据源1有 {len(rows1)} 条记录，数据源2有 {len(rows2)} 条记录")

    # 比较列数
    if len(columns1) != len(columns2):
        raise ValueError(f"查询结果列数不一致：数据源1有 {len(columns1)} 列，数据源2有 {len(columns2)} 列")

    # 逐行逐字段比较
    for i, (row1, row2) in enumerate(zip(rows1, rows2)):
        for j, (col1, col2, (val1, val2)) in enumerate(zip(columns1, columns2, zip(row1.values(), row2.values()))):
            if val1 != val2:
                raise ValueError(
                    f"查询结果字段值不一致：行 {i + 1}, 列 {j + 1}, 数据源1 {col1}:{val1}, 数据源2 {col2}:{val2}")


def compare_sql_oss_data(config, sql, csv_bucket, csv_file):
    """
    比较SQL查询结果与oss文件内容是否一致（注意查询的字段名可以不同，但查询的字段顺序一定要一致，同时查询行数据顺序也要一致）
    :param config: 数据源的配置信息
    :param sql: SQL查询语句
    :param csv_bucket: oss桶名
    :param csv_file: oss桶csv文件地址
    :return: 如果查询结果一致，返回空；如果查询结果不一致，返回具体的差异信息。
    """
    # 执行第一个SQL查询
    result = sql_executor(config, sql)
    if not result[0]:
        raise ValueError(f"sql数据源查询异常：{result}")
    # 将sql查询结果所有字段值均转化为字符串类型（若字段值为None类型则转化为空字符串）
    sql_rows = []
    for row in result[1]:
        sql_row = {key: str(value) if value is not None else '' for key, value in row.items()}
        sql_rows.append(sql_row)
    # 下载csv文件数据
    csv_file_data = oss_download_file_data(csv_bucket, csv_file)
    # 将csv数据转化为字典列表
    csv_rows = csv_to_dict_list(csv_file_data)
    # 比较记录数
    if len(sql_rows) != len(csv_rows):
        raise ValueError(f"查询结果记录数不一致：sql数据源有 {len(sql_rows)} 条记录，oss文件{csv_bucket}/{csv_file}有 {len(csv_rows)} 条记录")
    # 逐行逐字段比较
    differences = []
    for i, (row0, row1) in enumerate(zip(sql_rows, csv_rows)):
        for j, (val1, val2) in enumerate(zip(row0.values(), row1.values())):
            if val1 != val2:
                raise ValueError(
                    f"查询结果字段值不一致：行 {i + 1}, 列 {j + 1}, sql数据源的值为 {val1}, oss文件{csv_bucket}/{csv_file}的值为 {val2}")


def csv_to_dict_list(csv_content):
    """
    将CSV字节内容转换为字典列表
    :param csv_content: CSV文件内容（字节类型）
    :return: 字典列表
    """
    dict_list = []
    # 使用io.BytesIO将字节内容转换为文件对象
    with io.BytesIO(csv_content) as csvfile:
        # 使用csv.DictReader读取CSV内容
        csv_reader = csv.DictReader(io.TextIOWrapper(csvfile, encoding='utf-8'))
        for row in csv_reader:
            dict_list.append(row)
    return dict_list


def oss_upload_file_data(bucket_name, file_path, file_data):
    """
        将文件数据上传到阿里云OSS（该函数首先从阿里云的Vault服务中获取临时访问凭证，然后使用这些凭证通过OSS2库上传文件数据）
        :param bucket_name: OSS存储桶的名称
        :param file_path: 文件在OSS中的路径
        :param file_data: 要上传的文件数据，以字节形式上传
    """
    # 获取 OSS 临时凭证
    client = hvac.Client(url="http://vault.ali-bj-sit01.shuheo.net/")
    client.login('/v1/auth/approle/login', use_token=True, json={'role_id': 'testoss', "secret_id": "94692c9a-afbc-79d0-a8ce-d36a161926a1"})
    oss_credentials = client.secrets.aws.generate_credentials(name="testoss", mount_point='alicloud')
    oss_credentials_data = oss_credentials['data']
    access_key_id = oss_credentials_data['access_key']
    access_key_secret = oss_credentials_data['secret_key']
    security_token = oss_credentials_data['security_token']
    endpoint = 'http://oss-cn-beijing.aliyuncs.com'
    # 创建 Bucket 对象
    sts_auth = oss2.StsAuth(access_key_id, access_key_secret, security_token)
    bucket = oss2.Bucket(sts_auth, endpoint, bucket_name)
    # 上传文件
    result = bucket.put_object(file_path, file_data)
    if result.status != 200:
        raise ValueError(f"Failed to upload node data.")


def oss_download_file_data(bucket_name, file_path):
    """
    使用阿里云的OSS服务下载文件数据（该函数首先从阿里云的Vault服务中获取临时访问凭证，然后使用这些凭证通过OSS2库下载指定文件的数据）
    :param bucket_name: OSS存储桶的名称
    :param file_path: 要下载的文件在存储桶中的路径
    :return: 下载的文件数据，以字节形式返回
    """
    # 获取 OSS 临时凭证
    client = hvac.Client(url="http://vault.ali-bj-sit01.shuheo.net/")
    client.login('/v1/auth/approle/login', use_token=True, json={'role_id': 'testoss', "secret_id": "94692c9a-afbc-79d0-a8ce-d36a161926a1"})
    oss_credentials = client.secrets.aws.generate_credentials(name="testoss", mount_point='alicloud')
    oss_credentials_data = oss_credentials['data']
    access_key_id = oss_credentials_data['access_key']
    access_key_secret = oss_credentials_data['secret_key']
    security_token = oss_credentials_data['security_token']
    endpoint = 'http://oss-cn-beijing.aliyuncs.com'
    # 创建 Bucket 对象
    sts_auth = oss2.StsAuth(access_key_id, access_key_secret, security_token)
    bucket = oss2.Bucket(sts_auth, endpoint, bucket_name)
    # 下载文件
    result = bucket.get_object(file_path)
    if result.status != 200:
        raise ValueError(f"Failed to download node data.")
    return result.read()


def gdb_executor(config, dsl):
    """
    执行GDB数据平台DSL语句，返回查询结果
    :param config: 数据库链接信息
    :param dsl: 要执行的DSL语句
    :return: 查询结果，若执行失败则返回None
    """
    try:
        gdb_client = client.Client(**config)
        result = gdb_client.submit(dsl).all().result()
    except Exception as e:
        raise ValueError(f'Failed to execute GDB DSL: {str(e)}')
    finally:
        try:
            gdb_client.close()
        except:
            pass
    # 返回结果
    return result


def dp_sql_executor(project_name, sql):
    """
    通过发送HTTP POST请求执行一个DP SQL任务并函数返回执行任务ID，以便于后续根据任务ID查询执行结果。
    :param project_name: 项目名称，用于指定执行SQL的项目。
    :param sql: 要执行的SQL语句。
    :return task_id: 任务ID，用于追踪和管理执行的SQL任务。
    """
    # 定义请求URL
    url = 'http://datasparrow.apps01.ali-bj-sit03.shuheo.net/datasparrow/dp/dataprocess/execTask?r_e=datasparrow'
    # 定义请求头，包含认证信息
    headers = {
        'x-ds-token': '22b6f2ef43e1ddd1bb6ca9554dba54e9'
    }
    # 定义请求体，包含项目名称和任务ID
    data = {
        "projectName": project_name,
        "codeBody": sql,
        "operatorType": "OneService_SQL"
    }
    # 发送POST请求
    response = requests.post(url=url, headers=headers, json=data)
    # 检查响应状态码
    if response.status_code == 200:
        # 解析响应JSON
        result = response.json()
        # 提取任务ID
        task_id = result['data']['taskId']
        # 返回任务ID
        return task_id
    else:
        # 抛出错误
        raise ValueError(f'DP SQL任务执行失败, project_name: {project_name}, resp_code: {response.status_code}, resp_info: {response.text}')


def get_dp_result(project_name, task_id):
    """
    通过HTTP POST请求从DP平台获取即席查询任务结果。
    :param projectName (str): 项目名称。
    :param taskId (str): 任务ID。
    :return list: 包含数据处理结果的字典列表，每个字典代表一行数据。
    """
    # 定义请求URL
    url = 'http://datasparrow.apps01.ali-bj-sit03.shuheo.net/datasparrow/dp/dataprocess/getResult?r_e=datasparrow'
    # 定义请求头，包含认证信息
    headers = {
        'x-ds-token': '22b6f2ef43e1ddd1bb6ca9554dba54e9'
    }
    # 定义请求体，包含项目名称和任务ID
    data = {
        "projectName": project_name,
        "taskId": task_id
    }
    # 发送POST请求
    response = requests.post(url=url,headers=headers, json=data)
    # 检查响应状态码
    if response.status_code == 200:
        # 解析响应JSON
        result = response.json()
        result_data = result['data']
        if 'result' in result_data and result_data['result'] != '':
            # 将结果数据转换为字典列表
            result_list = json.loads(result_data['result'])
            # 提取表头
            headers = result_list[0]
            # 提取数据行
            rows = result_list[1:]
            # 将数据行转换为字典列表
            dict_list = [dict(zip(headers, row)) for row in rows]
            # 返回字典列表
            return dict_list
        else:
            # 抛出错误
            raise ValueError(f'DP即席查询结果为空, project_name: {project_name}, task_id: {task_id}, resp_code: {response.status_code}, resp_info: {response.text}')
    else:
        # 抛出错误
        raise ValueError(f'DP即席查询失败, project_name: {project_name}, task_id: {task_id}, resp_code: {response.status_code}, resp_info: {response.text}')


def dp_sql_executor_wait_result(project_name, sql, timeout=60, interval=5):
    """
    执行DP SQL查询并等待结果返回。
    :param project_name: 项目名称，用于指定执行SQL查询的项目环境。
    :param sql: 要执行的SQL查询语句。
    :param timeout: 可选参数，指定等待任务完成的最大时间，默认为60秒。
    :param interval: 可选参数，指定查询任务结果的请求频率，默认为5秒。
    :return 查询结果: 如果任务在指定时间内完成，则返回查询结果；否则抛出超时异常。
    """
    # 提交DP SQL查询任务，并获取任务ID
    task_id = dp_sql_executor(project_name, sql)
    # 记录开始时间，用于后续的超时判断
    start_time = time.time()
    # 循环检查任务状态，直到任务完成或超时
    while True:
        # 等待5秒后再次检查任务状态，减少对服务的请求频率
        time.sleep(interval)
        try:
            # 尝试获取DP SQL查询结果
            result = get_dp_result(project_name, task_id)
            # 如果成功获取结果，返回查询结果
            return result
        except ValueError as e:
            # 如果在指定时间内任务未完成，抛出超时异常
            if time.time() - start_time > timeout:
                raise ValueError(f'DP SQL任务执行超时, project_name: {project_name}, task_id: {task_id}')
            # 如果任务尚未完成，继续等待
            continue


def md5string(string):
    """
    将输入的字符串转换为MD5格式的哈希值
    :param: string (str): 需要转换为MD5哈希的字符串
    :return: 输入字符串的MD5哈希值，以十六进制表示
    """
    return hashlib.md5(string.encode()).hexdigest()


def sha256string(string):
    """
    计算输入字符串的SHA-256哈希值。
    :param string (str):: 输入字符串
    :return: SHA-256哈希值的十六进制表示
    """
    # 创建一个sha256哈希对象
    sha256 = hashlib.sha256()
    # 更新哈希对象以包含输入字符串的字节表示
    sha256.update(string.encode('utf-8'))
    # 返回哈希值的十六进制表示
    return sha256.hexdigest()


def uuid():
    """
    随机生成uuid
    :return: 返回36位小写uuid
    """
    import uuid
    return str(uuid.uuid4())


def phone_number():
    """
    随机生成手机号码
    :return: 返回手机号码
    """
    # 随机生成手机号码前三位
    phone_prefix = random.choice(
        ['130', '131', '132', '133', '134', '135', '136', '137', '138', '139', '145', '147', '150', '151', '152', '153',
         '155', '156', '157', '158', '159', '170', '176', '177', '178', '180', '181', '182', '183', '184', '185', '186',
         '187', '188', '189', '149', '171', '173', '175', '172', '199', '166', '198', '146', '141', '174', '165', '191',
         '148', '167', '162', '195', '196', '193', '190'])
    # 随机生成手机号码后八位
    phone_suffix = ''.join(random.choice('0123456789') for _ in range(8))
    # 拼接手机号码
    phone_number = phone_prefix + phone_suffix
    return phone_number


def redis_get_keys_count(config, pattern):
    """
    使用 Lua 脚本根据模式批量查询Redis中的键。
    :param config (dict): Redis连接配置，包括host、port、db等信息。
    :param pattern (str): 匹配key的模式，例如 "prefix:*"。
    :return int: 匹配的键的数量。
    """
    try:
        pool = redis.ConnectionPool(**config)
        r = redis.StrictRedis(connection_pool=pool)
        # Lua 脚本用于统计匹配的 key 的数量
        lua_script = "local cursor = 0; local total_count = 0; repeat local result = redis.call('SCAN', cursor, 'MATCH', KEYS[1]); cursor = tonumber(result[1]); local keys = result[2]; total_count = total_count + #keys; until cursor == 0; return total_count"
        # 执行 Lua 脚本
        record_count = r.eval(lua_script, 1, pattern)
        return record_count
    except redis.exceptions.ConnectionError as e:
        raise ValueError(f"Redis connection error: {e}")
    except redis.exceptions.TimeoutError as e:
        raise ValueError(f"Redis timeout error: {e}")
    except Exception as e:
        raise ValueError(f"Redis unexpected error: {e}")
        

def redis_get_key(config, key):
    """
    从Redis中获取指定键的值。
    :param config (dict): Redis连接配置，包括host、port、db等信息。
    :param key (str): 要获取的Redis键。
    :return: str | None: 如果键存在且获取成功，则返回键的值，否则返回None。
    """
    try:
        # 创建Redis连接池
        pool = redis.ConnectionPool(**config)
        # 通过连接池创建Redis客户端实例
        r = redis.StrictRedis(connection_pool=pool)
        # 从Redis中获取键的值
        result = r.get(key)
        # 如果键不存在或值为None，则直接返回None
        if result is None:
            return None
        # 将获取到的值解码为UTF-8格式的字符串并返回
        return result.decode('utf-8')
    except redis.exceptions.ConnectionError as e:
        # 捕获并打印Redis连接错误
        raise ValueError(f"Redis connection error: {e}")
    except redis.exceptions.TimeoutError as e:
        # 捕获并打印Redis操作超时错误
        raise ValueError(f"Redis timeout error: {e}")
    except Exception as e:
        # 捕获其他异常错误并打印
        raise ValueError(f"Redis unexpected error: {e}")


def redis_get_keys(config, pattern):
    """
    根据模式批量查询Redis中的键值对。
    :param config (dict): Redis连接配置，包括host、port、db等信息。
    :param pattern (str): 匹配key的模式，例如 "prefix:*"。
    :return dict: 匹配的键值对。
    """
    try:
        # 创建Redis连接池
        pool = redis.ConnectionPool(**config)
        # 通过连接池创建Redis客户端实例
        r = redis.StrictRedis(connection_pool=pool)
        # 获取匹配的key列表
        keys = r.keys(pattern=pattern)
        if keys:
            # 批量获取键值对
            values = r.mget(keys)
            # 将键和值组合成字典
            result = {key.decode('utf-8'): value.decode('utf-8') if value is not None else None for key, value in zip(keys, values)}
            return result
        else:
            return {}
    except redis.exceptions.ConnectionError as e:
        raise ValueError(f"Redis connection error: {e}")
    except redis.exceptions.TimeoutError as e:
        raise ValueError(f"Redis timeout error: {e}")
    except Exception as e:
        raise ValueError(f"Redis unexpected error: {e}")
        

def redis_set_key(config, key, value):
    """
    设置Redis键值对。
    :param config (dict): Redis连接配置，包括host、port、db等信息。
    :param key (str): 要设置的键。
    :param value (str): 与键关联的值。
    :return bool: 键值对设置操作的结果，成功返回True，失败返回False。
    """
    try:
        # 创建Redis连接池
        pool = redis.ConnectionPool(**config)
        # 通过连接池创建Redis客户端实例
        r = redis.StrictRedis(connection_pool=pool)
        # 设置键值对，并将操作结果存储在result变量中
        return r.set(key, value)
    except redis.exceptions.ConnectionError as e:
        # 捕获并打印Redis连接错误
        raise ValueError(f"Redis connection error: {e}")
    except redis.exceptions.TimeoutError as e:
        # 捕获并打印Redis操作超时错误
        raise ValueError(f"Redis timeout error: {e}")
    except Exception as e:
        # 捕获其他异常错误并打印
        raise ValueError(f"Redis unexpected error: {e}")

def redis_set_keys(config, key_value_pairs):
    """
    批量设置Redis键值对。
    :param config (dict): Redis连接配置，包括host、port、db等信息。
    :param key_value_pairs (dict): 值对字典，例如 {'key1': 'value1', 'key2': 'value2'}。
    :return:
    """
    try:
        # 创建Redis连接池
        pool = redis.ConnectionPool(**config)
        # 通过连接池创建Redis客户端实例
        r = redis.StrictRedis(connection_pool=pool)
        # 批量设置键值对
        with r.pipeline() as pipe:
            for key, value in key_value_pairs.items():
                pipe.set(key, value)
            # 执行管道中的所有命令
            pipe.execute()
    except redis.exceptions.ConnectionError as e:
        # 捕获并打印Redis连接错误
        raise ValueError(f"Redis connection error: {e}")
    except redis.exceptions.TimeoutError as e:
        # 捕获并打印Redis操作超时错误
        raise ValueError(f"Redis timeout error: {e}")
    except Exception as e:
        # 捕获其他异常错误并打印
        raise ValueError(f"Redis unexpected error: {e}")


def redis_del_key(config, key):
    """
    删除Redis中的指定键。
    :param config (dict): Redis连接配置，包括host、port、db等信息。
    :param key (str): 要删除的Redis键。
    :return int: 成功删除键时返回1，否则返回0。
    """
    try:
        # 创建Redis连接池
        pool = redis.ConnectionPool(**config)
        # 通过连接池创建Redis客户端实例
        r = redis.StrictRedis(connection_pool=pool)
        # 删除指定的Redis键并返回结果
        return r.delete(key)
    except redis.exceptions.ConnectionError as e:
        # 捕获并抛出Redis连接错误
        raise ValueError(f"Redis connection error: {e}")
    except redis.exceptions.TimeoutError as e:
        # 捕获并抛出Redis操作超时错误
        raise ValueError(f"Redis timeout error: {e}")
    except Exception as e:
        # 捕获并抛出其他异常错误
        raise ValueError(f"Redis unexpected error: {e}")


def redis_del_keys(config, pattern):
    """
    根据模式批量删除Redis中的key。
    :param config (dict): Redis连接配置，包括host、port、db等信息。
    :param pattern (str): 匹配key的模式，例如 "prefix:*"。
    :return int: 删除的key数量。
    """
    try:
        # 创建Redis连接池
        pool = redis.ConnectionPool(**config)
        # 通过连接池创建Redis客户端实例
        r = redis.StrictRedis(connection_pool=pool)
        # 获取匹配的key列表
        keys = r.keys(pattern=pattern)
        print(keys)
        if keys:
            # 批量删除key
            deleted_count = r.delete(*keys)
            return deleted_count
        else:
            return 0
    except redis.exceptions.ConnectionError as e:
        raise ValueError(f"Redis connection error: {e}")
    except redis.exceptions.TimeoutError as e:
        raise ValueError(f"Redis timeout error: {e}")
    except Exception as e:
        raise ValueError(f"Redis unexpected error: {e}")


def get_date_by_the_month_day(the_month, the_day):
    """
    返回指定月指定日
    :param the_month: 1-本月、2-下月、3-下下月
    :param the_day: 指定日，当指定日超高当月最后一天时则自动取最后一天
    :return:
    """
    import calendar
    from datetime import datetime
    from dateutil.relativedelta import relativedelta
    target_month = datetime.now() + relativedelta(months=the_month-1)
    _, last_day = calendar.monthrange(target_month.year, target_month.month)
    if int(the_day) > last_day:
        result_date = datetime(target_month.year, target_month.month, last_day)
    else:
        result_date = datetime(target_month.year, target_month.month, int(the_day))
    return result_date.strftime("%Y-%m-%d")


def random_spliter(total, n):
    """
    将 total 随机分成 n 份，并确保这 n 份的总和为 total。
    :param total: 总数
    :param n: 分成的份数
    :return: 一个包含 n 个整数的列表，这些整数的总和为 total
    """
    if n <= 0:
        raise ValueError("n 必须大于 0")
    if total < n:
        raise ValueError("total 必须大于或等于 n")
    # 生成 n-1 个随机数
    random_points = sorted(random.sample(range(1, total), n - 1))
    # 计算每一份的值
    parts = [random_points[0]]
    for i in range(1, len(random_points)):
        parts.append(random_points[i] - random_points[i - 1])
    parts.append(total - random_points[-1])
    return parts


def cartesian_product(params_dict):
    """
    生成给定字典参数的所有可能组合的笛卡尔积。
    :param params_dict: 字典，键是参数名，值是参数的可能取值列表
    :return: 包含所有可能组合的列表
    """
    from itertools import product
    # 获取字典的键和对应的值列表
    keys = params_dict.keys()
    values = params_dict.values()
    # 使用 itertools.product 生成笛卡尔积
    combinations = list(product(*values))
    # 将每个组合转换为字典
    result = [dict(zip(keys, combination)) for combination in combinations]
    return result


def get_mac():
    """返回机器MAC地址
    :return: MAC地址
    """
    import psutil
    for interface, addrs in psutil.net_if_addrs().items():
        for addr in addrs:
            if addr.family == psutil.AF_LINK:
                return addr.address


def get_user_login_info(user_name):
    """
    根据用户名获取password与secret
    :param user_name: 用户账号，支持两种：张三016、zhangsan016
    :return:password, secret
    """
    
    run_url = f'{base_url}/htestengine/web/get_user_login_info?r_c=SHUHE_SIT'
    run_params = {
        'userName': user_name,
        'userMac': get_mac()
    }
    try:
        reponse = requests.post(url=run_url, params=run_params).json()
        return reponse['password'], reponse['key']
    except requests.ConnectionError:
        raise ValueError('Failed to get user login info: Connection error')
    except Exception as e:
        raise ValueError('Failed to get user login info:' + str(e) + str(reponse))


def get_user_port():
    """依据当前系统登录账号，哈希计算出指定范围内的端口
    :return: 端口
    """
    # 获取当前登录用户名
    login_user = os.getlogin()
    # 使用 SHA-256 哈希函数对字符串进行哈希
    hash_object = hashlib.sha256(login_user.encode())
    hash_hex = hash_object.hexdigest()
    # 将哈希值转换为整数
    hash_int = int(hash_hex, 16)
    # 使用取模运算将哈希值压缩到端口范围内9600~10000
    return (hash_int % 400) + 9600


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
        system = platform.system()
        chrome_path = get_chrome_path(system)
        browser = p.chromium.launch(headless=True, executable_path=chrome_path, args=['--start-maximized', '--disable-web-security'], slow_mo=100)
        context = browser.new_context(no_viewport=True, user_agent='Mozilla/5.0 （Windows NT 10.0; Win64; x64） AppleWebKit/537.36 （KHTML, like Gecko） evolution/1.1')
        # browser = p.chromium.launch(headless=False)
        # # browser = p.firefox.launch(headless=False)
        # context = browser.new_context()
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


def post_query_request(token, instance_name, schema_name, sql):
	"""
	封装POST请求，用于查询生产环境数据
    :param token: token
    :param instance_name: 实例名
    :param schema_name: 数据库名
    :param sql: sql查询语句
    :return: sql单页查询结果
	"""
	headers = {"X-TOKEN": token}
	body = {
		"instanceName": instance_name,
		"schemaName": schema_name,
		"queryStatement": sql
	}
	try:
		url = 'http://moka.dmz.prod.caijj.net/midwareopr/firekylin/exec-query'
		response = requests.post(url, headers=headers, json=body, timeout=30)
		response.raise_for_status()
		return response.json()
	except requests.exceptions.RequestException as e:
		print(f"请求失败: {e}")
		return None


def get_query_request_records(token, instance_name, schema_name, count_sql, query_sql_template):
	"""
	根据总数和查询语句模板，分页获取所有记录
    :param token: token
    :param instance_name: 实例名
    :param schema_name: 数据库名
    :param count_sql: sql计数查询语句
    :param query_sql_template: sql结果查询语句模板
    :return: 所有页查询结果
	"""
	count_response = post_query_request(token, instance_name, schema_name, count_sql)
	if not count_response or count_response.get("queryStatus") != "SUCCESS":
		print("获取记录总数失败")
		return None

	row_count = count_response["result"][0]["row_count"]
	print(f"总记录数：{row_count}")
	query_pages = math.ceil(int(row_count) / 1000)
	all_records = []

	for i in range(query_pages):
		offset = i * 1000
		query_sql = query_sql_template.format(offset=offset)
		query_response = post_query_request(token, instance_name, schema_name, query_sql)
		if query_response and query_response.get("queryStatus") == "SUCCESS":
			all_records.extend(query_response["result"])
		else:
			print(f"分页查询第 {i + 1} 页失败")
			return None
	return all_records


def verify_json_consistency(list_a, list_b):
    """
    对比两个包含 uid 和 json_data 的列表。
    如果不一致，直接抛出异常 (ValueError)。

    :param list_a: 第一个结果列表 [{'uid': '...', 'json_data': '...'}, ...]
    :param list_b: 第二个结果列表
    """

    # 1. 转换列表为字典映射，方便按 UID 查找
    # 格式: {'uid_val': 'json_string', ...}
    map_a = {item['uid']: item['json_data'] for item in list_a}
    map_b = {item['uid']: item['json_data'] for item in list_b}

    # 2. 对比 UID 集合是否一致
    uids_a = set(map_a.keys())
    uids_b = set(map_b.keys())

    if uids_a != uids_b:
        diff_a = uids_a - uids_b
        diff_b = uids_b - uids_a
        error_msg = "UID 列表不一致！"
        if diff_a: error_msg += f"\nList A 独有: {diff_a}"
        if diff_b: error_msg += f"\nList B 独有: {diff_b}"
        raise ValueError(error_msg)

    print(f"UID 数量一致 (共 {len(uids_a)} 个)，开始逐条比对 JSON 内容...")

    # 3. 遍历每个 UID 进行深度比对
    for uid in uids_a:
        json_str_a = map_a[uid]
        json_str_b = map_b[uid]

        # 解析 JSON 字符串
        try:
            data_a = json.loads(json_str_a)
        except json.JSONDecodeError:
            raise ValueError(f"[UID: {uid}] List A 中的 json_data 不是有效的 JSON 格式。")

        try:
            data_b = json.loads(json_str_b)
        except json.JSONDecodeError:
            raise ValueError(f"[UID: {uid}] List B 中的 json_data 不是有效的 JSON 格式。")

        # 3.1 对比字段名 (Keys)
        keys_a = set(data_a.keys())
        keys_b = set(data_b.keys())

        if keys_a != keys_b:
            missing_in_b = keys_a - keys_b
            missing_in_a = keys_b - keys_a
            raise ValueError(
                f"[UID: {uid}] 字段结构不一致！\n"
                f"List A 独有字段: {missing_in_b}\n"
                f"List B 独有字段: {missing_in_a}"
            )

        # 3.2 对比字段值 (Values)
        for key in keys_a:
            val_a = data_a[key]
            val_b = data_b[key]

            # 注意：这里进行严格比对，包括数据类型 (例如 "1" != 1)
            # 如果需要忽略类型差异（如全转字符串），需在此处做处理
            if val_a != val_b:
                print(json_str_a)
                print(json_str_b)
                raise ValueError(
                    f"[UID: {uid}] 字段值不匹配！\n"
                    f"字段名: {key}\n"
                    f"List A 值: {val_a} (类型: {type(val_a).__name__})\n"
                    f"List B 值: {val_b} (类型: {type(val_b).__name__})"
                )
    print("比对通过：两个列表的所有 UID 及其对应的 JSON 数据完全一致。")


def get_chrome_path(system):
    """根据系统类型获取Chrome路径"""
    if system == "Windows":
        import winreg
        reg_paths = [
            r"HKEY_LOCAL_MACHINE\SOFTWARE\WOW6432Node\Microsoft\Windows\CurrentVersion\App Paths\chrome.exe",
            r"HKEY_LOCAL_MACHINE\SOFTWARE\Microsoft\Windows\CurrentVersion\App Paths\chrome.exe",
            r"SOFTWARE\Wow6432Node\Microsoft\Windows\CurrentVersion\Uninstall\Google Chrome",
            r"SOFTWARE\Microsoft\Windows\CurrentVersion\Uninstall\Google Chrome"
        ]
        for path in reg_paths:
            try:
                key = winreg.OpenKey(winreg.HKEY_LOCAL_MACHINE, path)
                if "Uninstall" in path:
                    chrome_path, _ = winreg.QueryValueEx(key, "InstallLocation")
                else:
                    chrome_path, _ = winreg.QueryValueEx(key, "")
                chrome_path = chrome_path.strip() + "\\chrome.exe"
                winreg.CloseKey(key)
                return chrome_path
            except FileNotFoundError:
                continue
        # 如果注册表中没有找到，尝试使用 where 命令查找
        try:
            result = subprocess.run(['where', 'chrome.exe'], capture_output=True, text=True, encoding='utf-8',
                                    errors='ignore', check=True)
            chrome_path = result.stdout.strip().split('\n')[0]
            return chrome_path
        except Exception as ee:
            return None
    elif system == "Darwin":
        try:
            result = subprocess.run(['mdfind', "kMDItemCFBundleIdentifier == 'com.google.Chrome'"], capture_output=True,
                                    text=True, encoding='utf-8', errors='ignore', check=True)
            paths = result.stdout.split('\n')
            for path in paths:
                if 'Google Chrome.app' in path:
                    chrome_path = path + '/Contents/MacOS/Google Chrome'
                    # return chrome_path.replace(' ', '\\ ')
                    return chrome_path
            return None
        except Exception as e:
            return None
    else:  # Linux
        return 'google-chrome'



if __name__ == "__main__":
    run()