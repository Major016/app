-- IVR自动化测试平台数据库DDL脚本
-- 数据库: knowledge
-- 字符集: utf8mb4

-- 1. 用户表
CREATE TABLE `users` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(60) NOT NULL COMMENT '用户名',
  `password` varchar(255) NOT NULL COMMENT '密码(加密)',
  `organization` varchar(200) NOT NULL COMMENT '组织机构',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '状态:0.离职,1.在职',
  `role` tinyint(4) NOT NULL DEFAULT '1' COMMENT '角色:0.管理员,1.普通用户',
  `created_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
  `updated_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_status` (`status`),
  KEY `idx_role` (`role`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='用户信息表';

-- 2. IVR测试用例表
CREATE TABLE `ivr_test_cases` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `case_code` varchar(50) NOT NULL COMMENT '用例编号',
  `case_name` varchar(200) NOT NULL COMMENT '用例名称',
  `priority` tinyint(4) NOT NULL DEFAULT '0' COMMENT '优先级:0.P0,1.P1,2.P2',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '状态:0.禁用,1.启用',
  `precondition` text COMMENT '用例描述',
  `created_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
  `updated_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_case_code` (`case_code`),
  KEY `idx_case_name` (`case_name`),
  KEY `idx_priority` (`priority`),
  KEY `idx_status` (`status`),
  KEY `idx_created_by` (`created_by`),
  KEY `idx_updated_by` (`updated_by`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='IVR测试用例表';

-- 3. IVR测试步骤表
CREATE TABLE `ivr_test_steps` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `case_id` bigint(20) unsigned NOT NULL COMMENT '用例ID',
  `step_order` int(11) NOT NULL COMMENT '步骤序号',
  `action` tinyint(4) NOT NULL DEFAULT '0' COMMENT '动作:0.拨号,1.按键,2.挂断',
  `value` varchar(500) DEFAULT NULL COMMENT '动作值',
  `wait_duration` INT UNSIGNED DEFAULT NULL COMMENT '等待时间',
  `expected_value` varchar(500) DEFAULT NULL COMMENT '预期值',
  `created_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
  `updated_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_case_id` (`case_id`),
  KEY `idx_step_order` (`step_order`),
  KEY `idx_action` (`action`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_updated_at` (`updated_at`),
  CONSTRAINT `fk_test_steps_case_id` FOREIGN KEY (`case_id`) REFERENCES `ivr_test_cases` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='IVR测试步骤表';

-- 4. 执行集表
CREATE TABLE `execution_sets` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `set_name` varchar(200) NOT NULL COMMENT '执行集名称',
  `status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '执行状态:0.已停止,1.执行中,2-停止中',
  `remark` text COMMENT '备注',
  `created_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
  `updated_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_set_name` (`set_name`),
  KEY `idx_status` (`status`),
  KEY `idx_created_by` (`created_by`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='测试执行集表';

-- 5. 执行集用例关联表
CREATE TABLE `execution_set_cases` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `set_id` bigint(20) unsigned NOT NULL COMMENT '执行集ID',
  `case_id` bigint(20) unsigned NOT NULL COMMENT '用例ID',
  `history_id` bigint(20) unsigned DEFAULT NULL COMMENT '最近执行历史ID，用来关联执行结果，未执行时为null',
  `created_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
  `updated_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_set_case` (`set_id`, `case_id`),
  KEY `idx_set_id` (`set_id`),
  KEY `idx_case_id` (`case_id`),
  KEY `idx_history_id` (`history_id`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_updated_at` (`updated_at`),
  CONSTRAINT `fk_set_cases_set_id` FOREIGN KEY (`set_id`) REFERENCES `execution_sets` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_set_cases_case_id` FOREIGN KEY (`case_id`) REFERENCES `ivr_test_cases` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_set_cases_history_id` FOREIGN KEY (`history_id`) REFERENCES `case_execution_history` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='执行集用例关联表';

-- 6. 用例执行历史表
CREATE TABLE `case_execution_history` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `set_id` bigint(20) unsigned NOT NULL COMMENT '执行集ID',
  `case_id` bigint(20) unsigned NOT NULL COMMENT '用例ID',
  `execution_result` tinyint(4) NOT NULL DEFAULT '0' COMMENT '执行结果:0.未执行,1.排队中,2.执行中,3.执行成功,4.执行失败',
  `executor` varchar(64) DEFAULT NULL COMMENT '执行人',
  `execution_duration` int(11) DEFAULT NULL COMMENT '执行耗时(秒)',
  `start_time` datetime NULL DEFAULT NULL COMMENT '执行开始时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '执行结束时间',
  `failure_reason` text COMMENT '失败原因',
  `case_snapshot` json COMMENT '用例快照(执行时的用例状态)',
  `created_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
  `updated_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_set_id` (`set_id`),
  KEY `idx_case_id` (`case_id`),
  KEY `idx_execution_result` (`execution_result`),
  KEY `idx_executor` (`executor`),
  KEY `idx_start_time` (`start_time`),
  KEY `idx_end_time` (`end_time`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_updated_at` (`updated_at`),
  CONSTRAINT `fk_execution_history_set_id` FOREIGN KEY (`set_id`) REFERENCES `execution_sets` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_execution_history_case_id` FOREIGN KEY (`case_id`) REFERENCES `ivr_test_cases` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='用例执行历史表';

-- 7. 测试步骤执行结果表
CREATE TABLE `step_execution_results` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `history_id` bigint(20) unsigned NOT NULL COMMENT '执行历史ID',
  `step_order` int(11) NOT NULL COMMENT '步骤序号',
  `step_result` tinyint(4) NOT NULL DEFAULT '0' COMMENT '步骤执行结果:0.未执行,1.执行成功,2.执行失败',
  `actual_result` text COMMENT '实际结果',
  `oss_file_path` varchar(200) DEFAULT NULL COMMENT '录音文件OSS地址',
  `created_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
  `updated_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_history_id` (`history_id`),
  KEY `idx_step_order` (`step_order`),
  KEY `idx_step_result` (`step_result`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_updated_at` (`updated_at`),
  CONSTRAINT `fk_step_results_history_id` FOREIGN KEY (`history_id`) REFERENCES `case_execution_history` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='测试步骤执行结果表';

-- 初始化管理员用户 (密码: 123@qaz)
INSERT INTO `users` (`username`, `password`, `organization`, `status`, `role`, `created_by`, `updated_by`)
VALUES ('admin', '$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj3bp.gSUadG', '系统管理', 0, 0, 'system', 'system');

-- 8. 配置信息表
CREATE TABLE `configs` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `conf_code` varchar(60) NOT NULL COMMENT '配置参数code',
  `conf_name` varchar(60) NOT NULL COMMENT '配置参数名称',
  `conf_value` varchar(255) DEFAULT NULL COMMENT '配置参数值',
  `created_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
  `updated_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_conf_code` (`conf_code`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='配置信息表';


-- 9. 主叫号码表
CREATE TABLE `caller_numbers` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `number` varchar(20) NOT NULL COMMENT '号码',
  `passwd` varchar(255) NOT NULL COMMENT '密码(加密)',
  `domain` varchar(255) NOT NULL COMMENT 'SIP域',
  `proxy` varchar(255) DEFAULT NULL COMMENT 'SIP代理',
  `remark` varchar(255) DEFAULT NULL COMMENT '号码描述',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '状态:0.禁用,1.启用',
  `created_by` varchar(64) NOT NULL DEFAULT '' COMMENT '创建人',
  `updated_by` varchar(64) NOT NULL DEFAULT '' COMMENT '更新人',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_number` (`number`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='主叫号码表';