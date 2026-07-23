-- htestai.chat_conversation_attachment definition

CREATE TABLE `chat_conversation_attachment` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `message_id` bigint(20) DEFAULT NULL COMMENT '会话ID',
  `file_name` varchar(64) NOT NULL DEFAULT '' COMMENT '文件名',
  `file_type` varchar(24) NOT NULL DEFAULT '' COMMENT '文件类型',
  `file_url` text COMMENT '文件地址',
  `parsed_content` mediumtext COMMENT '附件解析后的内容',
  `is_del` int(11) DEFAULT '0' COMMENT '是否删除：0-否｜1-是',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_message_id` (`message_id`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=101 DEFAULT CHARSET=utf8mb4 COMMENT='对话附件记录表';


-- htestai.chat_conversation_message definition

CREATE TABLE `chat_conversation_message` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `session_id` bigint(20) NOT NULL COMMENT '会话ID',
  `role` varchar(20) NOT NULL COMMENT '角色',
  `content` mediumtext COMMENT '消息内容',
  `status` tinyint(1) NOT NULL DEFAULT '0' COMMENT '处理状态: 0-未处理 | 1-已处理',
  `chat_type` varchar(64) NOT NULL DEFAULT '' COMMENT '聊天类型：1-用例生成｜2-规则生成｜3-聊天助手',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `message_key` varchar(64) NOT NULL DEFAULT '' COMMENT '对话消息Key',
  PRIMARY KEY (`id`),
  KEY `idx_message_id` (`session_id`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=533 DEFAULT CHARSET=utf8mb4 COMMENT='对话消息记录表';


-- htestai.chat_conversation_session definition

CREATE TABLE `chat_conversation_session` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` varchar(64) NOT NULL DEFAULT '' COMMENT '用户ID',
  `user_name` varchar(64) NOT NULL DEFAULT '' COMMENT '用户名称',
  `is_current` int(11) DEFAULT '0' COMMENT '是否当前会话：0-否｜1-是',
  `model_name` varchar(64) NOT NULL DEFAULT '' COMMENT '模型名称',
  `chat_type` varchar(64) NOT NULL DEFAULT '' COMMENT '聊天类型：1-用例生成｜2-规则生成｜3-聊天助手',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id_is_current` (`user_id`,`is_current`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=108 DEFAULT CHARSET=utf8mb4 COMMENT='会话信息表';


-- htestai.chat_generate_rule definition

CREATE TABLE `chat_generate_rule` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `message_id` bigint(20) NOT NULL COMMENT '消息ID',
  `rule_type` varchar(30) NOT NULL DEFAULT '' COMMENT '规则类型:界面与交互规则|字段校验规则|状态流转规则|计算与逻辑规则|联动与依赖规则|权限与可见性规则|提示与反馈规则|兼容与性能规则',
  `rule_desc` varchar(1024) NOT NULL DEFAULT '' COMMENT '规则描述',
  `rule_priority` tinyint(1) DEFAULT '1' COMMENT '优先级：0-P0|1-P1|2-P2',
  `product` varchar(255) NOT NULL DEFAULT '' COMMENT '产品名称',
  `module_name` varchar(255) NOT NULL DEFAULT '' COMMENT '模块名称',
  `function_name` varchar(255) NOT NULL DEFAULT '' COMMENT '功能名称',
  `ext` varchar(1024) NOT NULL DEFAULT '' COMMENT '拓展字段',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `rule_accept` tinyint(1) DEFAULT '0' COMMENT '是否采纳： 0-默认| 1-点赞| 2-点踩',
  `feature_name` varchar(255) NOT NULL DEFAULT '' COMMENT '功能点名',
  `index_num` varchar(16) NOT NULL DEFAULT '' COMMENT '序号',
  PRIMARY KEY (`id`),
  KEY `idx_message_id` (`message_id`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=641 DEFAULT CHARSET=utf8mb4 COMMENT='自动生成规则表';

-- htestai.chat_generate_testcase definition

CREATE TABLE `chat_generate_testcase` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `message_id` bigint(20) NOT NULL COMMENT '消息ID',
  `name` varchar(255) NOT NULL COMMENT '用例名称',
  `type` varchar(25) DEFAULT NULL COMMENT '用例类型',
  `priority` varchar(50) DEFAULT NULL COMMENT '用例优先级',
  `status` varchar(25) DEFAULT NULL COMMENT '用例状态',
  `nature` tinyint(1) DEFAULT '1' COMMENT '用例性质，1-正例，2-反例',
  `purpose` tinyint(1) DEFAULT '1' COMMENT '用例用途，1-系统测试，2-冒烟测试，3-验收测试',
  `maintainer` varchar(50) DEFAULT NULL COMMENT '用例负责人',
  `demand_id` varchar(120) DEFAULT NULL COMMENT '需求ID',
  `demand_name` varchar(999) DEFAULT NULL COMMENT '需求名称',
  `prerequisite` text COMMENT '前置条件',
  `steps` text COMMENT '测试步骤（JSON格式）',
  `remark` text COMMENT '备注',
  `tags` varchar(1000) DEFAULT NULL COMMENT '标签',
  `sort` int(11) DEFAULT NULL COMMENT '用例排序',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_message_id` (`message_id`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='自动生成测试用例表';


-- htestai.common_config definition

CREATE TABLE `common_config` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `config_key` varchar(128) NOT NULL COMMENT '配置键，唯一标识',
  `config_value` mediumtext COMMENT '配置值',
  `is_enabled` int(2) DEFAULT '1' COMMENT '是否启用：0-禁用|1-启用',
  `is_del` int(2) DEFAULT '0' COMMENT '是否删除：0-未删除|1-已删除',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `description` varchar(512) DEFAULT NULL COMMENT '描述',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`),
  KEY `idx_is_enabled` (`is_enabled`),
  KEY `idx_is_del` (`is_del`),
  KEY `idx_updated_at` (`updated_at`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COMMENT='通用配置表';


-- htestai.knowledge_base_attachment definition

CREATE TABLE `knowledge_base_attachment` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '附件ID',
  `attachment_type` varchar(30) NOT NULL DEFAULT '' COMMENT '附件类型：UI交互图|ER图|类图|用例图|流程图|时序图|状态机图|架构图|部署图|其他',
  `attachment_name` varchar(255) NOT NULL DEFAULT '' COMMENT '附件名称',
  `attachment_path` varchar(255) NOT NULL DEFAULT '' COMMENT '附件存储路径',
  `attachment_desc` varchar(1024) NOT NULL DEFAULT '' COMMENT '附件描述',
  `parent_type` varchar(50) NOT NULL DEFAULT '' COMMENT '关联实体类型：Module|Function|FeatureVersion)',
  `parent_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '关联实体ID',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_updated_at` (`updated_at`) USING BTREE,
  KEY `idx_parent` (`parent_type`,`parent_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测试知识库-附件表';

-- htestai.knowledge_base_feature definition

CREATE TABLE `knowledge_base_feature` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '功能点ID',
  `feature_name` varchar(255) NOT NULL DEFAULT '' COMMENT '功能点名称',
  `feature_priority` varchar(12) NOT NULL DEFAULT 'P1' COMMENT '重要等级：P0|P1|P2｜P3',
  `function_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '所属功能ID',
  `owner` varchar(20) NOT NULL DEFAULT '' COMMENT '负责人',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `feature_desc` text COMMENT '功能点描述',
  PRIMARY KEY (`id`),
  KEY `idx_updated_at` (`updated_at`) USING BTREE,
  KEY `idx_function_id` (`function_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COMMENT='测试知识库-功能点表';

-- htestai.knowledge_base_feature_version definition

CREATE TABLE `knowledge_base_feature_version` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '版本ID',
  `feature_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '所属功能点ID',
  `version_number` varchar(50) NOT NULL DEFAULT '' COMMENT '版本号 (如: v1.0, v2.1)',
  `version_desc` text COMMENT '版本描述',
  `version_status` int(2) NOT NULL DEFAULT '0' COMMENT '版本状态：0-草稿|1-已上线|2-已下线',
  `req_no` varchar(50) NOT NULL DEFAULT '' COMMENT '需求ID',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_req_no` (`req_no`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`) USING BTREE,
  KEY `idx_feature_id` (`feature_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COMMENT='测试知识库-功能点版本表';

-- htestai.knowledge_base_function definition

CREATE TABLE `knowledge_base_function` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '功能ID',
  `function_name` varchar(255) NOT NULL DEFAULT '' COMMENT '功能名称',
  `function_type` int(2) NOT NULL DEFAULT '1' COMMENT '功能类型：0-核心功能|1-普通功能',
  `function_status` int(2) NOT NULL DEFAULT '1' COMMENT '模块状态：0-无效｜1-有效',
  `module_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '所属模块ID',
  `function_desc` text COMMENT '功能描述',
  `owner` varchar(20) NOT NULL DEFAULT '' COMMENT '负责人',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `function_priority` varchar(12) NOT NULL DEFAULT 'P1' COMMENT '重要等级：P0|P1|P2｜P3',
  PRIMARY KEY (`id`),
  KEY `idx_updated_at` (`updated_at`) USING BTREE,
  KEY `idx_module_id` (`module_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COMMENT='测试知识库-功能表';

-- htestai.knowledge_base_module definition

CREATE TABLE `knowledge_base_module` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '模块ID',
  `module_name` varchar(255) NOT NULL DEFAULT '' COMMENT '模块名称',
  `module_type` int(2) NOT NULL DEFAULT '1' COMMENT '模块类型：0-核心模块|1-普通模块',
  `module_status` int(2) NOT NULL DEFAULT '1' COMMENT '模块状态：0-无效｜1-有效',
  `product_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '所属产品ID',
  `module_desc` text COMMENT '模块描述',
  `owner` varchar(20) NOT NULL DEFAULT '' COMMENT '负责人',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `module_priority` varchar(12) NOT NULL DEFAULT 'P1' COMMENT '重要等级：P0|P1|P2｜P3',
  PRIMARY KEY (`id`),
  KEY `idx_updated_at` (`updated_at`) USING BTREE,
  KEY `idx_product_id` (`product_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COMMENT='测试知识库-模块表';

-- htestai.knowledge_base_product definition

CREATE TABLE `knowledge_base_product` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '产品ID',
  `product_code` varchar(128) NOT NULL COMMENT '产品编码，来自外部系统',
  `product_name` varchar(255) NOT NULL DEFAULT '' COMMENT '产品名称',
  `product_line` varchar(20) NOT NULL DEFAULT '' COMMENT '产品线',
  `product_status` varchar(20) NOT NULL DEFAULT '' COMMENT 'TO_PUBLISH-待发布|PUBLISHED-已发布|OFFLINE_APPROVING-下线审批中|OFFLINE-已下线|PUBLISHED_APPROVING-发布审批中',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_product_code` (`product_code`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=239 DEFAULT CHARSET=utf8mb4 COMMENT='测试知识库-产品表';

-- htestai.knowledge_base_rule definition

CREATE TABLE `knowledge_base_rule` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '规则ID',
  `rule_type` varchar(30) NOT NULL DEFAULT '' COMMENT '规则类型:界面与交互规则|字段校验规则|状态流转规则|计算与逻辑规则|联动与依赖规则|权限与可见性规则|提示与反馈规则|兼容与性能规则',
  `rule_desc` varchar(1024) NOT NULL DEFAULT '' COMMENT '规则描述',
  `feature_version_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '所属功能点版本ID',
  `order_index` int(11) NOT NULL DEFAULT '0' COMMENT '规则在列表中的排序顺序',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_updated_at` (`updated_at`) USING BTREE,
  KEY `idx_feature_version_id` (`feature_version_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COMMENT='测试知识库-规则表';


-- htestai.task_execution_log definition

CREATE TABLE `task_execution_log` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` bigint(20) NOT NULL COMMENT '任务ID，关联task_management表',
  `process_id` bigint(20) DEFAULT NULL COMMENT '关联ID：需求分析ID/规则提取ID/用例生成ID',
  `process_type` int(2) NOT NULL COMMENT '处理类型：1-文档预处理|2-图片预处理|3-需求分析|4-规则提取|5-用例生成',
  `start_time` datetime DEFAULT NULL COMMENT '开始分析时间',
  `end_time` datetime DEFAULT NULL COMMENT '分析结束时间',
  `process_result` int(2) NOT NULL DEFAULT '0' COMMENT '处理结果：0-处理中|1-成功|2-失败',
  `result_detail` text COMMENT '处理结果详情',
  `oss_path` varchar(512) DEFAULT NULL COMMENT 'OSS存储路径',
  `data_type` varchar(64) DEFAULT NULL COMMENT '文件类型',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`) USING BTREE,
  KEY `idx_process_id` (`process_id`) USING BTREE,
  KEY `idx_process_type` (`process_type`) USING BTREE,
  KEY `idx_process_result` (`process_result`) USING BTREE,
  KEY `idx_start_time` (`start_time`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=681 DEFAULT CHARSET=utf8mb4 COMMENT='任务执行运行日志表';


-- htestai.task_management definition

CREATE TABLE `task_management` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(255) NOT NULL COMMENT '任务标题',
  `task_type` varchar(64) NOT NULL COMMENT '任务类型：需求分析|规则程序|用例生成',
  `analysis_type` int(2) NOT NULL COMMENT '文本分析方式：1-全文|2-切片',
  `process_mode` int(2) NOT NULL COMMENT '处理方式：1-批量处理|2-即时聊天',
  `process_status` varchar(64) NOT NULL DEFAULT '待处理' COMMENT '处理状态：待处理|处理中|处理完成',
  `product_name` varchar(128) NOT NULL COMMENT '产品名称，如：P0093-催收平台、P0097-呼叫中心',
  `source_key` varchar(64) DEFAULT NULL COMMENT 'Wiki页面ID，如：381891440',
  `source_name` varchar(256) DEFAULT NULL COMMENT 'Wiki页面title名称',
  `requester` varchar(32) NOT NULL COMMENT '需求提出人中文名',
  `req_no` varchar(32) DEFAULT NULL COMMENT 'REQ编号，如：REQ-1008',
  `req_name` varchar(256) DEFAULT NULL COMMENT 'REQ名称',
  `text_model` varchar(128) DEFAULT NULL COMMENT '文本模型',
  `vl_model` varchar(128) DEFAULT NULL COMMENT '视觉语言模型',
  `started_at` datetime DEFAULT NULL COMMENT '开始时间',
  `completed_at` datetime DEFAULT NULL COMMENT '完成时间',
  `duration` bigint(20) DEFAULT NULL COMMENT '处理耗时（秒）',
  `is_del` int(2) DEFAULT '0' COMMENT '是否删除：0-未删除|1-已删除',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_cache` int(2) NOT NULL DEFAULT '1' COMMENT '是否使用缓存：0-不使用|1-使用',
  PRIMARY KEY (`id`),
  KEY `idx_task_type` (`task_type`) USING BTREE,
  KEY `idx_process_status` (`process_status`) USING BTREE,
  KEY `idx_product_name` (`product_name`) USING BTREE,
  KEY `idx_req_no` (`req_no`) USING BTREE,
  KEY `idx_requester` (`requester`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=68 DEFAULT CHARSET=utf8mb4 COMMENT='任务管理表';


-- htestai.task_requirement_analysis definition

CREATE TABLE `task_requirement_analysis` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` bigint(20) NOT NULL COMMENT '任务ID，关联task_management表',
  `requirement_overview` mediumtext COMMENT '需求概述',
  `total_score` varchar(20) DEFAULT NULL COMMENT '综合评分（0-100分）',
  `quality_rating` varchar(32) DEFAULT NULL COMMENT '质量评级：优秀|良好|一般|较差|很差',
  `core_suggestion` mediumtext COMMENT '核心建议',
  `is_del` int(2) DEFAULT '0' COMMENT '是否删除：0-未删除|1-已删除',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_id` (`task_id`) USING BTREE,
  KEY `idx_quality_rating` (`quality_rating`) USING BTREE,
  KEY `idx_total_score` (`total_score`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=51 DEFAULT CHARSET=utf8mb4 COMMENT='需求分析基本信息表';


-- htestai.task_requirement_highlight_risk definition

CREATE TABLE `task_requirement_highlight_risk` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `analysis_id` bigint(20) NOT NULL COMMENT '需求分析ID，关联requirement_analysis表',
  `type` int(2) NOT NULL COMMENT '类型：1-需求亮点|2-需求风险',
  `category` varchar(64) DEFAULT NULL COMMENT '分类名称（亮点类别或风险类别）',
  `sub_category` varchar(128) DEFAULT NULL COMMENT '子分类',
  `severity_level` varchar(32) DEFAULT NULL COMMENT '严重程度：P1(高)|P2(中)|P3(低)|P4(微小)，仅风险项有',
  `description` text COMMENT '亮点/风险描述',
  `source_quote` varchar(512) DEFAULT NULL COMMENT '来源(PRD原文引用)',
  `improvement_suggestion` text COMMENT '改进建议',
  `sort_order` int(4) DEFAULT '1' COMMENT '排序序号',
  `is_del` int(2) DEFAULT '0' COMMENT '是否删除：0-未删除|1-已删除',
  `created_by` varchar(20) NOT NULL DEFAULT 'AI' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT 'AI' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_submit` int(2) NOT NULL DEFAULT '0' COMMENT '是否提报：0-否|1-是',
  PRIMARY KEY (`id`),
  KEY `idx_analysis_id` (`analysis_id`) USING BTREE,
  KEY `idx_type` (`type`) USING BTREE,
  KEY `idx_severity_level` (`severity_level`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1016 DEFAULT CHARSET=utf8mb4 COMMENT='需求亮点与风险表';


-- htestai.task_requirement_score_detail definition

CREATE TABLE `task_requirement_score_detail` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `analysis_id` bigint(20) NOT NULL COMMENT '需求分析ID，关联requirement_analysis表',
  `dimension` varchar(32) NOT NULL COMMENT '评分维度：完整性|清晰性|可测性|一致性|逻辑性',
  `weight` int(3) NOT NULL COMMENT '权重百分比(1-100)',
  `score` decimal(5,2) NOT NULL COMMENT '评分(1-10)',
  `score_reason` text COMMENT '评分原因',
  `sort_order` int(4) DEFAULT '1' COMMENT '排序序号',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_analysis_id` (`analysis_id`) USING BTREE,
  KEY `idx_dimension` (`dimension`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=307 DEFAULT CHARSET=utf8mb4 COMMENT='需求分析评分依据表';


-- htestai.task_rule_extract definition

CREATE TABLE `task_rule_extract` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` bigint(20) NOT NULL COMMENT '任务ID，关联task_management表',
  `rule_desc` text NOT NULL COMMENT '规则描述',
  `rule_type` varchar(64) NOT NULL DEFAULT '' COMMENT '规则类型：UI交互规则|状态流转规则|逻辑处理规则|权限控制规则|字段校验规则|计算规则|联动与依赖规则|提示与反馈规则|兼容与性能规则',
  `rule_priority` varchar(16) NOT NULL DEFAULT 'P0' COMMENT '优先级：P0|P1|P2｜P3',
  `module_name` varchar(128) NOT NULL DEFAULT '' COMMENT '所属模块',
  `function_name` varchar(128) NOT NULL DEFAULT '' COMMENT '所属功能',
  `feature_name` varchar(128) NOT NULL DEFAULT '' COMMENT '所属功能点',
  `storage_status` int(2) DEFAULT '0' COMMENT '入库状态：0-未入库|1-已入库',
  `sort_order` int(4) DEFAULT '1' COMMENT '排序序号',
  `is_del` int(2) DEFAULT '0' COMMENT '是否删除：0-未删除|1-已删除',
  `created_by` varchar(20) NOT NULL DEFAULT 'AI' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT 'AI' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `feature_id` bigint(20) DEFAULT NULL COMMENT '知识库-功能点ID',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`) USING BTREE,
  KEY `idx_rule_type` (`rule_type`) USING BTREE,
  KEY `idx_rule_priority` (`rule_priority`) USING BTREE,
  KEY `idx_storage_status` (`storage_status`) USING BTREE,
  KEY `idx_created_at` (`created_at`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='规则提取表';

-- htestai.task_testcase_generate definition

CREATE TABLE `task_testcase_generate` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` bigint(20) NOT NULL COMMENT '任务ID，关联task_management表',
  `case_name` varchar(255) NOT NULL COMMENT '用例名称',
  `module_name` varchar(128) NOT NULL DEFAULT '' COMMENT '所属模块',
  `function_name` varchar(128) NOT NULL DEFAULT '' COMMENT '所属功能',
  `feature_name` varchar(128) NOT NULL DEFAULT '' COMMENT '所属功能点',
  `type` varchar(32) NOT NULL COMMENT '类型：功能测试-functional',
  `nature` int(2) NOT NULL DEFAULT '1' COMMENT '性质：1-正例|2-反例',
  `priority` varchar(16) NOT NULL DEFAULT 'P0' COMMENT '优先级：P0|P1|P2',
  `precondition` text COMMENT '前置条件',
  `test_steps` mediumtext COMMENT '测试步骤(JSON格式)',
  `storage_status` int(2) DEFAULT '0' COMMENT '入库状态：0-未入库|1-已入库',
  `sort_order` int(4) DEFAULT '1' COMMENT '排序序号',
  `is_del` int(2) DEFAULT '0' COMMENT '是否删除：0-未删除|1-已删除',
  `created_by` varchar(20) NOT NULL DEFAULT 'AI' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT 'AI' COMMENT '更新人中文名',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `purpose` int(2) NOT NULL DEFAULT '1' COMMENT '用例用途：1-功能测试|2-冒烟测试|3-验收测试|4-UED验收|5-性能测试|6-安全测试|7-验证测试|8-冒烟&验证',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`) USING BTREE,
  KEY `idx_type` (`type`) USING BTREE,
  KEY `idx_nature` (`nature`) USING BTREE,
  KEY `idx_priority` (`priority`) USING BTREE,
  KEY `idx_storage_status` (`storage_status`) USING BTREE,
  KEY `idx_module_name` (`module_name`) USING BTREE,
  KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用例生成表';