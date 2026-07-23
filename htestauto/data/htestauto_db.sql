-- htestauto.ai_generate_fuzzing_reqdo definition

CREATE TABLE `ai_generate_fuzzing_reqdo` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` bigint(20) NOT NULL COMMENT '任务ID',
  `status` int(2) NOT NULL DEFAULT '1' COMMENT '类型：0-已使用、1-待使用',
  `req_content` text COMMENT '生成的请求报文',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `case_id` bigint(20) NOT NULL COMMENT '用例ID',
  `fuzzing_id` varchar(200) NOT NULL COMMENT '模糊测试用例唯一标识，用于生成覆盖率',
  `run_log_id` bigint(20) NOT NULL COMMENT 'task_case_run_log主键ID',
  `last_id` bigint(20) DEFAULT NULL COMMENT '上一条请求数据ID',
  `line_coverage` varchar(200) DEFAULT NULL COMMENT '行覆盖率',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1863 DEFAULT CHARSET=utf8mb4 COMMENT='AI生成请求数据';


-- htestauto.case_change_log definition

CREATE TABLE `case_change_log` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `type` int(2) NOT NULL DEFAULT '1' COMMENT '类型：1-参数值, 2-传值, 3-检查点, 4-前置动作, 5-后置动作, 6-过滤参数',
  `change_type` int(2) NOT NULL DEFAULT '1' COMMENT '变更类型：1-新增, 2-修改, 3-删除',
  `case_id` bigint(20) NOT NULL COMMENT '用例ID',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_case_id` (`case_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用例数据变更日志表';


-- htestauto.case_data definition

CREATE TABLE `case_data` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_id` bigint(20) NOT NULL COMMENT '用例ID',
  `param_key` varchar(128) DEFAULT NULL COMMENT '参数key，格式为uuid',
  `param_value` mediumtext COMMENT '参数值',
  `value_type` int(2) DEFAULT NULL COMMENT '参数值类型：1-常值, 2-复合型, 3-数据类用例的数据格式',
  `value_detail` text COMMENT '类型为复合型时具体的json格式，数据类用例的参数脚本',
  `env` varchar(16) NOT NULL DEFAULT '' COMMENT '环境：DEV, SIT, PRE, PROD',
  `source` int(2) NOT NULL DEFAULT '1' COMMENT '参数来源，1-接口本身；2-请求入口',
  `param_in` varchar(50) DEFAULT NULL COMMENT '参数所属位置，标记请求入口中的参数化数据',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `parent_key` varchar(128) DEFAULT NULL COMMENT '参数值',
  `param_seq` bigint(20) DEFAULT NULL COMMENT '创建时间戳',
  PRIMARY KEY (`id`),
  KEY `idx_case_id` (`case_id`)
) ENGINE=InnoDB AUTO_INCREMENT=8015 DEFAULT CHARSET=utf8mb4 COMMENT='用例参数数据表';


-- htestauto.case_data_action definition

CREATE TABLE `case_data_action` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_id` bigint(20) NOT NULL COMMENT '用例ID',
  `env` varchar(16) NOT NULL DEFAULT '' COMMENT '环境：DEV, SIT, PRE, PROD',
  `category` int(2) NOT NULL DEFAULT '1' COMMENT '动作类型：1-前置动作, 2-后置动作',
  `name` varchar(128) NOT NULL DEFAULT '' COMMENT '标题',
  `type` int(4) NOT NULL DEFAULT '1' COMMENT '类型：1-数据源, 2-数据服务',
  `datasource_id` bigint(20) NOT NULL COMMENT '数据源ID或数据产品ID',
  `content` text COMMENT '数据源SQL脚本或数据服务申请基本信息',
  `input_param` text COMMENT '输入参数，json格式，如：[{"paramName":"参数名","paramValue":"值","valueType":2, "valueDetail":valueDetailVO}]',
  `output_param` text COMMENT '输出参数，json格式，如：[{"paramName":"参数名","paramValue":"值","valueType":2, "valueDetail":valueDetailVO}]',
  `execute_time` int(4) NOT NULL DEFAULT '1' COMMENT '执行次数',
  `trigger_mode` int(2) NOT NULL DEFAULT '1' COMMENT '后置动作执行时机，1-总是执行；2-成功时执行；3-失败时执行',
  `sort` int(2) DEFAULT '1' COMMENT '排序',
  `action_key` varchar(100) DEFAULT NULL COMMENT '前后置动作的唯一key',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_case_id` (`case_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4351 DEFAULT CHARSET=utf8mb4 COMMENT='用例前后置动作数据表';


-- htestauto.case_data_assert definition

CREATE TABLE `case_data_assert` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_id` bigint(20) NOT NULL COMMENT '用例ID',
  `env` varchar(16) NOT NULL DEFAULT '' COMMENT '环境：DEV, SIT, PRE, PROD',
  `type` int(4) NOT NULL DEFAULT '1' COMMENT '类型：1-传值, 2-检查点;',
  `title` varchar(256) NOT NULL DEFAULT '' COMMENT '标题，如：state(状态)',
  `name` varchar(256) NOT NULL DEFAULT '' COMMENT '传值名，如：状态',
  `from_type` int(2) DEFAULT NULL COMMENT '来源：1-请求head, 2-请求path, 3-请求param, 4-请求body, 5-应答head, 6-应答body，若为自定义断言则本字段为空',
  `from_id` varchar(128) DEFAULT NULL COMMENT '参数key',
  `array_logic_detail` text COMMENT '数组元素定位逻辑，json格式，例如：{"logic": "1-按照索引位置, 2-按照值匹配","value":"{"fields":"value1"}"}',
  `operator_logic_detail` text COMMENT '运算符逻辑，json格式，例如: {"valueType": "1-内置, 2-复合型","value": "传值/等于","valueDetail": "复合型json详情"}',
  `expect_logic_detail` text COMMENT '传值名或检查点预期值，json格式，例如: {"valueType": "1-常值;2-复合型","value": "123","valueDetail": "复合型检查点json详情"}',
  `sort` int(2) DEFAULT '1' COMMENT '排序',
  `timeout` int(4) DEFAULT '0' COMMENT '最大超时时间，单位:s',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_case_id` (`case_id`),
  KEY `idx_from_id` (`from_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9046 DEFAULT CHARSET=utf8mb4 COMMENT='用例传值及检查点数据表';


-- htestauto.case_info definition

CREATE TABLE `case_info` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(256) NOT NULL DEFAULT '' COMMENT '用例名称',
  `type` int(2) NOT NULL DEFAULT '1' COMMENT '用例类型：1-单用例, 2-流程用例, 3-子用例',
  `nature` int(2) NOT NULL DEFAULT '1' COMMENT '用例性质：1-正例, 2-反例',
  `purpose` int(2) NOT NULL DEFAULT '1' COMMENT '用例用途：1-功能测试, 2-冒烟测试, 3-验收测试, 4-UED验收, 5-性能测试, 6-安全测试, 7-验证测试, 8-冒烟&验证',
  `priority` varchar(16) NOT NULL DEFAULT 'P2' COMMENT '用例等级：P0, P1, P2, P3',
  `status` int(2) NOT NULL DEFAULT '1' COMMENT '用例状态：0-初始化, 1-待维护, 2-已维护, 3-已废弃',
  `description` text COMMENT '用例描述',
  `scope_id` varchar(64) DEFAULT NULL COMMENT '测试模块ID，来源于HTestOne测试模块ID',
  `scope_name` varchar(255) DEFAULT NULL COMMENT '测试模块名称，来源于HTestOne',
  `entity_type` int(2) DEFAULT NULL COMMENT '被测对象类型：1-接口, 2-WEB端，3-数据库',
  `entity_id` varchar(64) DEFAULT NULL COMMENT '被测对象ID，如：apicenter平台apiId，数据源主键ID，UI自动化测试模板主键ID',
  `entity_version` varchar(16) DEFAULT NULL COMMENT '被测对象版本',
  `entity_app` varchar(64) DEFAULT NULL COMMENT '被测对象所属应用',
  `entry_id` bigint(20) DEFAULT NULL COMMENT '用例请求入口，仅单用例和子用例存在该值',
  `owner` varchar(20) DEFAULT NULL COMMENT '负责人中文名',
  `org` varchar(50) DEFAULT NULL COMMENT '负责组中文名，如：风险中台测试组',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `env` varchar(64) DEFAULT 'SIT' COMMENT '环境标签,例如: DEV,SIT',
  `browser_mode` varchar(20) NOT NULL DEFAULT 'PRIVATE' COMMENT '浏览器模式：PRIVATE-独占, REUSE-复用',
  `project_name` varchar(125) DEFAULT NULL COMMENT '项目名',
  `project_id` varchar(64) DEFAULT NULL COMMENT '项目ID',
  `done_at` datetime DEFAULT NULL COMMENT '首次维护完成时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1779 DEFAULT CHARSET=utf8mb4 COMMENT='用例基本信息表';


-- htestauto.case_run_step definition

CREATE TABLE `case_run_step` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `run_log_id` bigint(20) NOT NULL COMMENT 'task_case_run_log主键ID',
  `type` int(4) DEFAULT NULL COMMENT '类型：1-前置动作, 2-用例编译, 3-请求组装, 4-通讯收发, 5-应答解析, 6-断言处理, 7-后置动作',
  `run_status` int(4) NOT NULL DEFAULT '1' COMMENT '执行状态：1-未执行, 2-排队中, 3-执行中, 4-执行成功, 5-执行失败',
  `run_duration` bigint(20) DEFAULT NULL COMMENT '执行耗时（ms）',
  `run_start` bigint(13) DEFAULT NULL COMMENT '执行开始时间',
  `run_end` bigint(13) DEFAULT NULL COMMENT '执行结束时间',
  `run_result` mediumtext COMMENT '执行结果描述',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_run_log_id_type` (`run_log_id`,`type`)
) ENGINE=InnoDB AUTO_INCREMENT=143810 DEFAULT CHARSET=utf8mb4 COMMENT='用例执行记录步骤信息表';


-- htestauto.case_set_detail definition

CREATE TABLE `case_set_detail` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_set_id` bigint(20) NOT NULL COMMENT '执行集ID',
  `case_id` bigint(20) NOT NULL COMMENT '用例ID',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `enable` int(2) NOT NULL DEFAULT '1' COMMENT '执行集用例：0-禁用|1-启用',
  PRIMARY KEY (`id`),
  KEY `idx_case_collection_id` (`case_set_id`),
  KEY `idx_case_id` (`case_id`)
) ENGINE=InnoDB AUTO_INCREMENT=47 DEFAULT CHARSET=utf8mb4 COMMENT='执行集关联用例表';


-- htestauto.case_set_info definition

CREATE TABLE `case_set_info` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(256) NOT NULL DEFAULT '' COMMENT '执行集名称',
  `env` varchar(16) NOT NULL DEFAULT '' COMMENT '环境：DEV, SIT, PRE, PROD',
  `run_mode` int(2) NOT NULL DEFAULT '1' COMMENT '执行方式：1-并行, 2-串行',
  `app` varchar(256) DEFAULT NULL COMMENT '应用，逗号分割',
  `cron_express` varchar(256) DEFAULT NULL COMMENT '定时任务cron表达式',
  `next_run_time` bigint(13) DEFAULT NULL COMMENT '定时任务下次运行时间，单位ms',
  `status` int(2) NOT NULL DEFAULT '1' COMMENT '类型：1-有效, 0-无效',
  `owner` varchar(20) DEFAULT NULL COMMENT '负责人',
  `org` varchar(128) DEFAULT NULL COMMENT '负责人所在组',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=74 DEFAULT CHARSET=utf8mb4 COMMENT='执行集基本信息表';


-- htestauto.case_set_run definition

CREATE TABLE `case_set_run` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_set_id` bigint(20) NOT NULL COMMENT '执行集ID',
  `type` varchar(32) NOT NULL COMMENT '执行集触发类型',
  `task_id` bigint(20) NOT NULL COMMENT '任务ID',
  `task_name` varchar(128) NOT NULL COMMENT '任务名',
  `run_id` varchar(64) DEFAULT NULL COMMENT 'BCDS触发ID',
  `app_name` varchar(64) DEFAULT NULL COMMENT '应用名',
  `app_version` varchar(16) DEFAULT NULL COMMENT '制品版本',
  `total` int(6) DEFAULT NULL COMMENT '用例总数',
  `success` int(6) DEFAULT NULL COMMENT '用例成功数',
  `fail` int(6) DEFAULT NULL COMMENT '用例失败数',
  `start_at` timestamp NULL DEFAULT NULL COMMENT '任务开始时间',
  `end_at` timestamp NULL DEFAULT NULL COMMENT '任务结束时间',
  `duration` bigint(20) DEFAULT NULL COMMENT '执行耗时(秒)',
  `status` int(2) NOT NULL DEFAULT '0' COMMENT '状态：0-待处理，1-运行中，2-成功，3-失败',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `app_list` varchar(512) DEFAULT NULL COMMENT '定时任务，查询当前所有应用部署版本',
  PRIMARY KEY (`id`),
  KEY `idx_case_collection_id` (`case_set_id`),
  KEY `idx_run_id` (`run_id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=63 DEFAULT CHARSET=utf8mb4 COMMENT='执行集运行记录表';

-- htestauto.conf_account_info definition

CREATE TABLE `conf_account_info` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `account` varchar(50) NOT NULL COMMENT '账号',
  `password` varchar(128) NOT NULL COMMENT '密码',
  `key` varchar(128) NOT NULL COMMENT '密钥',
  `mac` text NOT NULL COMMENT 'MAC地址',
  `owner` varchar(50) DEFAULT NULL COMMENT '负责人姓名',
  `org` varchar(50) DEFAULT NULL COMMENT '负责组名，如：风险中台测试组',
  `created_by` varchar(45) DEFAULT NULL COMMENT '创建人',
  `updated_by` varchar(45) DEFAULT NULL COMMENT '更新人',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_updated_at` (`updated_at`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COMMENT='账户信息表';


-- htestauto.conf_datasource definition

CREATE TABLE `conf_datasource` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(64) NOT NULL DEFAULT '' COMMENT '名称',
  `app` varchar(64) NOT NULL DEFAULT '' COMMENT '所属应用',
  `type` varchar(20) NOT NULL DEFAULT 'mysql' COMMENT '类型：mysql, redis, dataphin, polardb, tidb, mangodb',
  `status` int(2) NOT NULL DEFAULT '1' COMMENT '状态：0-停用, 1-启用',
  `created_by` varchar(20) DEFAULT NULL COMMENT '创建人中文名',
  `updated_by` varchar(20) DEFAULT NULL COMMENT '更新人中文名',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_app_name` (`app`)
) ENGINE=InnoDB AUTO_INCREMENT=677 DEFAULT CHARSET=utf8mb4 COMMENT='数据源配置表';


-- htestauto.conf_datasource_connect definition

CREATE TABLE `conf_datasource_connect` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `datasource_id` bigint(20) NOT NULL COMMENT '数据源ID',
  `name` varchar(256) NOT NULL DEFAULT '' COMMENT '连接的别名，例如：app1的redis',
  `env` varchar(10) DEFAULT NULL COMMENT '环境：DEV, SIT, PRE, PROD',
  `url` varchar(256) DEFAULT NULL COMMENT '连接URL',
  `username` varchar(128) DEFAULT NULL COMMENT '连接用户名',
  `password` varchar(512) DEFAULT NULL COMMENT '连接密码,加密存储',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_datasource_id` (`datasource_id`)
) ENGINE=InnoDB AUTO_INCREMENT=674 DEFAULT CHARSET=utf8mb4 COMMENT='数据源连接信息表';

-- htestauto.conf_field definition

CREATE TABLE `conf_field` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `source` int(2) NOT NULL DEFAULT '0' COMMENT '参数来	源，0:关键字|1:函数|2:请求入口',
  `source_id` bigint(20) NOT NULL COMMENT '来源ID',
  `key` varchar(64) NOT NULL DEFAULT '' COMMENT '字段KEY（系统生成FIELD_xxxxx）',
  `name` varchar(64) NOT NULL DEFAULT '' COMMENT '字段名',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `value` varchar(512) DEFAULT NULL COMMENT '默认值',
  `description` varchar(128) DEFAULT NULL COMMENT '参数说明',
  PRIMARY KEY (`id`),
  KEY `idx_key` (`key`),
  KEY `idx_source_source_id` (`source`,`source_id`)
) ENGINE=InnoDB AUTO_INCREMENT=94 DEFAULT CHARSET=utf8mb4 COMMENT='配置-字段表';

-- htestauto.conf_function definition

CREATE TABLE `conf_function` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `function_name` varchar(128) NOT NULL DEFAULT '' COMMENT '函数名称，唯一',
  `type` int(2) NOT NULL DEFAULT '1' COMMENT '类型。1-系统内置;2-自定义',
  `code_type` varchar(64) NOT NULL DEFAULT 'Python' COMMENT '语言类型,Java/Python',
  `name` varchar(64) NOT NULL DEFAULT '' COMMENT '函数功能说明',
  `description` varchar(512) NOT NULL DEFAULT '' COMMENT '详细描述',
  `code_detail` mediumtext COMMENT '详细代码',
  `param_num` int(4) NOT NULL DEFAULT '0' COMMENT '参数个数。参数为元祖,此处为-1',
  `status` int(2) NOT NULL DEFAULT '1' COMMENT '状态。1-有效,0-无效',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `function_list` text COMMENT '函数组列表',
  `engine` varchar(12) DEFAULT NULL COMMENT '执行引擎-selenium,playwright',
  `owner` varchar(20) DEFAULT NULL COMMENT '负责人中文名',
  `org` varchar(50) DEFAULT NULL COMMENT '负责组中文名，如：风险中台测试组',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=52 DEFAULT CHARSET=utf8mb4 COMMENT='自定义函数表';

-- htestauto.conf_function_sub definition

CREATE TABLE `conf_function_sub` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `parent_id` bigint(20) NOT NULL COMMENT '模块ID',
  `function_name` varchar(128) NOT NULL DEFAULT '' COMMENT '函数名称，唯一',
  `name` varchar(64) NOT NULL COMMENT '函数功能说明',
  `status` int(2) NOT NULL DEFAULT '1' COMMENT '状态：1-启用,0-停用',
  `param_num` int(4) NOT NULL DEFAULT '0' COMMENT '参数个数',
  `param_list` varchar(512) NOT NULL DEFAULT '' COMMENT '参数列表',
  `header` text COMMENT '代码的import',
  `title` varchar(256) NOT NULL DEFAULT '' COMMENT '带参数的函数名称，left(str,len)',
  `code_detail` text COMMENT '逻辑代码',
  `description` text COMMENT '函数功能描述',
  `owner` varchar(20) DEFAULT NULL COMMENT '负责人中文名',
  `org` varchar(50) DEFAULT NULL COMMENT '负责组中文名，如：风险中台测试组',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=197 DEFAULT CHARSET=utf8mb4 COMMENT='函数信息表';


-- htestauto.conf_keyword definition

CREATE TABLE `conf_keyword` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(64) NOT NULL COMMENT '关键字',
  `function_name` varchar(64) NOT NULL COMMENT '功能名',
  `type` int(2) NOT NULL DEFAULT '0' COMMENT '关键字类型：0-方法、1-框架',
  `status` int(2) NOT NULL DEFAULT '1' COMMENT '状态：0-停用、1-启用',
  `engine` varchar(12) NOT NULL COMMENT '引擎-selenium,playwright',
  `key` varchar(64) NOT NULL DEFAULT '' COMMENT '关键字KEY（系统生成KEY_xxxxx）',
  `script_type` varchar(20) NOT NULL DEFAULT 'python' COMMENT '脚本类型 python、sql',
  `code_detail` text COMMENT '实现代码',
  `description` varchar(128) NOT NULL DEFAULT '' COMMENT '详细描述',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `owner` varchar(20) DEFAULT NULL COMMENT '负责人中文名',
  `org` varchar(50) DEFAULT NULL COMMENT '负责组中文名，如：风险中台测试组',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COMMENT='配置-关键字表';

-- htestauto.conf_module_relation definition

CREATE TABLE `conf_module_relation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `caller_type` int(2) NOT NULL DEFAULT '0' COMMENT '调用方类型，0:函数|1:关键字|2:自定义脚本步骤',
  `caller_id` bigint(20) NOT NULL COMMENT '调用方ID',
  `module_id` bigint(20) NOT NULL COMMENT '被调模块ID',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_caller_id` (`caller_id`),
  KEY `idx_module_id` (`module_id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COMMENT='配置-模块调用关系表';

-- htestauto.conf_variable definition

CREATE TABLE `conf_variable` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(128) NOT NULL COMMENT '变量名',
  `purpose` varchar(20) DEFAULT '' COMMENT '变量用途',
  `nature` int(2) NOT NULL COMMENT '变量性质：0-内置、1-自定义',
  `type` int(2) NOT NULL COMMENT '变量类型：0-字符型、1-枚举型、2-文件型',
  `status` int(2) NOT NULL COMMENT '变量状态：0-停用、1-启用',
  `value` mediumtext COMMENT '变量值',
  `file` varchar(128) DEFAULT NULL COMMENT '文件地址',
  `description` varchar(256) DEFAULT NULL COMMENT '变量描述',
  `created_by` varchar(20) DEFAULT NULL COMMENT '创建人',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_by` varchar(20) DEFAULT NULL COMMENT '更新人',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `function_name` varchar(256) NOT NULL COMMENT '功能名',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=38 DEFAULT CHARSET=utf8mb4 COMMENT='配置-变量表';

-- htestauto.css_instance_info definition

CREATE TABLE `css_instance_info` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '任务实例ID',
  `app_id` varchar(100) NOT NULL COMMENT '应用ID',
  `instance_id` varchar(64) NOT NULL COMMENT '任务实例ID',
  `job_group` varchar(128) NOT NULL COMMENT '任务组',
  `job_id` bigint(20) NOT NULL COMMENT '任务ID',
  `fire_time` bigint(20) NOT NULL COMMENT '需要的执行时间',
  `job_params` longtext COMMENT '任务静态参数',
  `recovery_policy` varchar(50) DEFAULT NULL COMMENT '恢复策略',
  `status` varchar(50) NOT NULL COMMENT '任务状态,等待派发WAITING/运行中RUNNING',
  `concurrent_block` varchar(50) DEFAULT 'NORMAL' COMMENT '并发阻塞:BLOCKED-并发阻塞/NORMAL-空闲',
  `session_id` varchar(255) DEFAULT NULL COMMENT '执行节点地址',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `job_name` varchar(100) NOT NULL COMMENT '任务名称',
  PRIMARY KEY (`id`),
  KEY `idx_session_id` (`session_id`) USING BTREE,
  KEY `idx_instance_id_status` (`instance_id`,`status`) USING BTREE,
  KEY `idx_job_status` (`job_id`,`status`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=9027284 DEFAULT CHARSET=utf8mb4 COMMENT='任务实例表';


-- htestauto.css_job_execute_log definition

CREATE TABLE `css_job_execute_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '日志主键ID',
  `instance_id` varchar(64) DEFAULT NULL COMMENT '任务实例ID',
  `app_id` varchar(100) NOT NULL COMMENT '应用ID',
  `job_group` varchar(128) NOT NULL COMMENT '任务组',
  `job_name` varchar(128) DEFAULT NULL COMMENT '任务名称',
  `job_id` bigint(20) NOT NULL COMMENT '任务ID',
  `job_params` longtext COMMENT '任务静态参数',
  `runtime_params` varchar(255) DEFAULT NULL COMMENT '运行时参数',
  `actual_trigger_time` bigint(20) DEFAULT NULL COMMENT '实际触发时间',
  `expected_trigger_time` bigint(20) DEFAULT NULL COMMENT '计划触发时间',
  `finished_time` bigint(20) DEFAULT NULL COMMENT '执行结束时间',
  `result` longtext COMMENT '执行结果',
  `running_times` bigint(20) DEFAULT NULL COMMENT '总执行次数,用于重试判断',
  `status` varchar(50) NOT NULL COMMENT '任务状态,运行中RUNNING/4:失败FAILED/5:成功SUCCESS',
  `timeout_flag` tinyint(1) DEFAULT NULL COMMENT '是否超时',
  `executor_address` varchar(255) DEFAULT NULL COMMENT '执行器节点地址',
  `recovery_flag` varchar(50) DEFAULT NULL COMMENT '是否是恢复执行日志',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_updated_at` (`updated_at`) USING BTREE,
  KEY `idx_job_status` (`job_name`,`status`) USING BTREE,
  KEY `idx_instance_id` (`instance_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=9023800 DEFAULT CHARSET=utf8mb4 COMMENT='任务执行日志表';


-- htestauto.css_job_group_info definition

CREATE TABLE `css_job_group_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `job_group` varchar(128) NOT NULL COMMENT '任务组',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_job_group` (`job_group`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=599 DEFAULT CHARSET=utf8mb4 COMMENT='任务组信息表';


-- htestauto.css_job_info definition

CREATE TABLE `css_job_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `app_id` varchar(100) DEFAULT NULL COMMENT '应用ID',
  `job_group` varchar(128) NOT NULL COMMENT '任务组',
  `job_name` varchar(128) DEFAULT NULL COMMENT '任务名称',
  `job_description` varchar(255) DEFAULT NULL COMMENT '任务描述',
  `job_params` text COMMENT '任务默认参数',
  `runtime_params` varchar(255) DEFAULT NULL COMMENT '运行时参数',
  `concurrency` int(11) DEFAULT NULL COMMENT '并发度,同时执行某个任务的最大线程数量',
  `concurrent_block` varchar(50) DEFAULT 'NORMAL' COMMENT '并发阻塞: BLOCKED-阻塞/NORMAL-空闲',
  `instance_retry_num` int(11) NOT NULL DEFAULT '0' COMMENT 'Instance重试次数',
  `instance_time_limit` bigint(20) NOT NULL DEFAULT '0' COMMENT '任务整体超时时间',
  `next_fire_time` bigint(20) DEFAULT NULL COMMENT '下一次调度时间',
  `processor_info` varchar(255) DEFAULT NULL COMMENT '执行器信息',
  `processor_type` varchar(50) NOT NULL DEFAULT 'SPRING_BEAN' COMMENT '执行器类型,SPRING_BEAN/CLASS',
  `status` varchar(50) NOT NULL COMMENT '状态,正常ENABLE/已禁用DISABLE',
  `time_expression` varchar(100) DEFAULT NULL COMMENT '时间表达式,内容取决于time_expression_type,CRON 或者FIX_RATE',
  `time_expression_type` varchar(50) NOT NULL COMMENT '时间表达式类型,CRON/FIX_RATE',
  `start_at` timestamp NULL DEFAULT NULL COMMENT '开始时间',
  `end_at` timestamp NULL DEFAULT NULL COMMENT '结束时间',
  `tag` varchar(255) DEFAULT NULL COMMENT 'TAG信息',
  `misfire_policy` varchar(50) DEFAULT NULL COMMENT '错过策略, FIRE_NOW/NO_OPS',
  `recovery_policy` varchar(50) DEFAULT NULL COMMENT '恢复策略, FIRE_NOW/NO_OPS',
  `extra` varchar(255) DEFAULT NULL COMMENT '扩展字段',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_job_name` (`job_name`) USING BTREE,
  KEY `idx_group_status_next` (`job_group`,`status`,`next_fire_time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COMMENT='任务信息表';


-- htestauto.css_schedule_lock definition

CREATE TABLE `css_schedule_lock` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '序号ID',
  `job_group` varchar(128) NOT NULL COMMENT '任务组',
  `lock_name` varchar(128) DEFAULT NULL COMMENT '名称',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_group_lock_name` (`job_group`,`lock_name`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=599 DEFAULT CHARSET=utf8mb4 COMMENT='数据库锁表';


-- htestauto.css_server_info definition

CREATE TABLE `css_server_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '容器ID',
  `session_id` varchar(128) NOT NULL COMMENT 'session连接',
  `job_group` varchar(128) NOT NULL COMMENT '任务组',
  `last_checkin_time` bigint(20) DEFAULT NULL COMMENT '上次报道时间',
  `server_ip` varchar(128) NOT NULL COMMENT '节点IP',
  `delegate` varchar(128) DEFAULT NULL COMMENT '委托人',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_session_id_job_group` (`session_id`,`job_group`) USING BTREE,
  KEY `idx_last_checkin_time` (`last_checkin_time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=5291965 DEFAULT CHARSET=utf8mb4 COMMENT='调度集群节点表';


-- htestauto.entry_info definition

CREATE TABLE `entry_info` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(256) NOT NULL DEFAULT '' COMMENT '名称，唯一',
  `type` int(2) NOT NULL DEFAULT '1' COMMENT '类型：1-API测试, 2-WEB测试, 3-数据库,4-API仿真',
  `app` varchar(64) NOT NULL DEFAULT '' COMMENT '应用名',
  `assemble_adapter` varchar(64) NOT NULL DEFAULT '' COMMENT '组装适配器',
  `protocol_adapter` varchar(64) DEFAULT NULL COMMENT '通讯适配器',
  `parse_adapter` varchar(64) DEFAULT NULL COMMENT '解析适配器',
  `script_adapter` varchar(64) DEFAULT NULL COMMENT '脚本适配器',
  `description` varchar(512) NOT NULL DEFAULT '' COMMENT '描述',
  `status` int(2) NOT NULL DEFAULT '1' COMMENT '状态：0-停用, 1-启用',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=28 DEFAULT CHARSET=utf8mb4 COMMENT='请求入口表';


-- htestauto.entry_info_param definition

CREATE TABLE `entry_info_param` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `entry_id` bigint(20) NOT NULL COMMENT '请求入口ID',
  `type` varchar(32) NOT NULL DEFAULT '' COMMENT '类型：req_header, req_cookie, req_query, req_path, req_body, rsp_header, rsp_cookie, rsp_body',
  `name` varchar(64) NOT NULL DEFAULT '' COMMENT '参数名',
  `value` text COMMENT '参数值，不同环境对应的值，json格式示例: {"dev": "value1","sit":"value2"}',
  `parameterized` int(2) NOT NULL DEFAULT '0' COMMENT '是否参数化：0-否,1-是',
  `description` varchar(512) NOT NULL DEFAULT '' COMMENT '描述',
  `param_key` varchar(80) DEFAULT NULL COMMENT '参数唯一key',
  `created_by` varchar(20) DEFAULT NULL COMMENT '创建人中文名',
  `updated_by` varchar(20) DEFAULT NULL COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_entry_id` (`entry_id`)
) ENGINE=InnoDB AUTO_INCREMENT=93 DEFAULT CHARSET=utf8mb4 COMMENT='请求入口中的参数';


-- htestauto.flow_sub_case definition

CREATE TABLE `flow_sub_case` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `case_id` bigint(20) NOT NULL COMMENT '流程用例ID',
  `sub_case_id` bigint(20) NOT NULL COMMENT '子用例ID',
  `sort` int(4) NOT NULL COMMENT '子用例的顺序',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_case_id` (`case_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1252 DEFAULT CHARSET=utf8mb4 COMMENT='流程用例与子用例关联表';


-- htestauto.mock_change_log definition

CREATE TABLE `mock_change_log` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `scene_id` bigint(20) NOT NULL COMMENT '场景ID',
  `change_type` varchar(128) NOT NULL DEFAULT '' COMMENT '变更类型(rule、resp)',
  `before_value` mediumtext COMMENT '变更前配置',
  `after_value` mediumtext COMMENT '变更后配置',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=59 DEFAULT CHARSET=utf8mb4 COMMENT='MOCK变更日志表';


-- htestauto.mock_conf_function definition

CREATE TABLE `mock_conf_function` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `function_name` varchar(128) NOT NULL DEFAULT '' COMMENT '函数名称，唯一',
  `name` varchar(64) NOT NULL DEFAULT '' COMMENT '函数功能说明',
  `param_num` int(4) NOT NULL DEFAULT '0' COMMENT '参数个数',
  `param_list` varchar(256) NOT NULL DEFAULT '' COMMENT '参数列表',
  `title` varchar(256) NOT NULL DEFAULT '' COMMENT '带参数的函数名称，left(str,len)',
  `code_detail` mediumtext COMMENT '详细代码',
  `description` varchar(512) NOT NULL DEFAULT '' COMMENT '详细描述',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COMMENT='MOCK自定义函数表';



-- htestauto.run_log_detail definition

CREATE TABLE `run_log_detail` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `run_log_id` bigint(20) NOT NULL COMMENT 'task_case_run_log主键ID',
  `relation_id` bigint(20) DEFAULT NULL COMMENT '前置动作ID、后置动作ID、过滤和断言ID',
  `type` int(4) DEFAULT NULL COMMENT '类型：1-请求参数, 2-请求报文, 3-请求文件, 4-应答参数, 5-应答报文, 6-应答文件, 7-前置动作, 8-后置动作, 9-过滤和断言',
  `content` mediumtext COMMENT '内容详情',
  `cloud_key` varchar(256) DEFAULT NULL COMMENT 'oss存储路径',
  `run_status` int(2) DEFAULT NULL COMMENT '执行结果',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_run_log_id_type` (`run_log_id`,`type`)
) ENGINE=InnoDB AUTO_INCREMENT=303510 DEFAULT CHARSET=utf8mb4 COMMENT='用例执行记录详情表';

-- htestauto.run_log_output_detail definition

CREATE TABLE `run_log_output_detail` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `run_log_detail_id` bigint(20) DEFAULT NULL COMMENT 'run_log_detail主键ID',
  `run_log_id` bigint(20) NOT NULL COMMENT 'task_case_run_log主键ID',
  `relation_id` bigint(20) NOT NULL COMMENT '步骤ID',
  `type` int(2) DEFAULT NULL COMMENT '类型：1-PRINT, 2-FILE',
  `name` mediumtext COMMENT '输出信息（文件名）',
  `cloud_key` text COMMENT 'oss存储路径、输出数据',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_run_log_detail_id` (`run_log_detail_id`),
  KEY `idx_run_log_id` (`run_log_id`)
) ENGINE=InnoDB AUTO_INCREMENT=55 DEFAULT CHARSET=utf8mb4 COMMENT='用例执行记录输出信息详情表';

-- htestauto.standard_mock_application definition

CREATE TABLE `standard_mock_application` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(255) NOT NULL COMMENT '项目名，标题',
  `app_name` varchar(255) NOT NULL COMMENT '应用名',
  `alias` varchar(255) DEFAULT NULL COMMENT '别名',
  `env` varchar(64) NOT NULL DEFAULT 'SIT' COMMENT '环境标签,例如: DEV,SIT',
  `switch_flag` int(2) NOT NULL DEFAULT '1' COMMENT 'mock开关：1-开启，0-关闭',
  `is_del` int(2) DEFAULT '0' COMMENT '是否删除',
  `source` int(2) NOT NULL DEFAULT '0' COMMENT '来源，0:应用中心|1:其他',
  `description` varchar(255) DEFAULT NULL COMMENT '描述',
  `created_by` varchar(45) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(45) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_app_name_alias` (`app_name`,`alias`)
) ENGINE=InnoDB AUTO_INCREMENT=28 DEFAULT CHARSET=utf8mb4 COMMENT='需要mock的应用配置表';

-- htestauto.standard_mock_gray_scale_config definition

CREATE TABLE `standard_mock_gray_scale_config` (
  `id` bigint(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(255) DEFAULT NULL COMMENT '名称',
  `type` varchar(25) DEFAULT NULL COMMENT '类型：api；app',
  `method` varchar(255) DEFAULT NULL COMMENT '接口请求方式',
  `url` varchar(255) DEFAULT NULL COMMENT '接口url匹配正则',
  `created_by` varchar(255) DEFAULT NULL COMMENT '创建人',
  `updated_by` varchar(255) DEFAULT NULL COMMENT '更新人',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=781 DEFAULT CHARSET=utf8 COMMENT='Mock灰度配置';

-- htestauto.standard_mock_interface definition

CREATE TABLE `standard_mock_interface` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(255) NOT NULL COMMENT '接口名称',
  `application_id` bigint(20) NOT NULL COMMENT '应用ID',
  `url` varchar(255) NOT NULL COMMENT '接口url',
  `method` varchar(255) NOT NULL COMMENT '接口请求方式',
  `switch_flag` int(2) NOT NULL DEFAULT '1' COMMENT 'mock开关：1-开启，0-关闭',
  `source` int(2) NOT NULL DEFAULT '0' COMMENT '接口来源，0:API平台|1:其他',
  `entity_id` varchar(64) DEFAULT NULL COMMENT '被测对象ID，如：apicenter平台apiId',
  `entity_version` varchar(16) DEFAULT NULL COMMENT '被测对象版本',
  `description` varchar(255) DEFAULT NULL COMMENT '描述',
  `is_del` int(2) DEFAULT '0' COMMENT '是否删除',
  `created_by` varchar(45) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(45) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_application_id` (`application_id`)
) ENGINE=InnoDB AUTO_INCREMENT=36 DEFAULT CHARSET=utf8mb4 COMMENT='需要mock的接口配置表';

-- htestauto.standard_mock_reply_log definition

CREATE TABLE `standard_mock_reply_log` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `interface_id` bigint(20) NOT NULL COMMENT '接口ID',
  `req_log` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '请求日志',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `app_name` varchar(256) DEFAULT NULL COMMENT '请求应用',
  `scene_id` bigint(20) DEFAULT NULL COMMENT '命中场景的ID',
  `resp_log` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '应答日志',
  PRIMARY KEY (`id`),
  KEY `idx_interface_id` (`interface_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1163 DEFAULT CHARSET=utf8mb4 COMMENT='MOCK接口日志表';

-- htestauto.standard_mock_resp_data definition

CREATE TABLE `standard_mock_resp_data` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `scene_id` bigint(20) NOT NULL COMMENT '场景ID',
  `param_key` varchar(128) DEFAULT NULL COMMENT '参数key，格式为uuid',
  `param_value` mediumtext COMMENT '参数值',
  `value_type` int(2) DEFAULT NULL COMMENT '参数值类型：1-常值, 2-复合型, 3-数据类用例的数据格式',
  `value_detail` text COMMENT '类型为复合型时具体的json格式，数据类用例的参数脚本',
  `env` varchar(16) NOT NULL DEFAULT '' COMMENT '环境：DEV, SIT, PRE, PROD',
  `source` int(2) NOT NULL DEFAULT '1' COMMENT '参数来源，1-接口本身；2-请求入口',
  `param_in` varchar(50) DEFAULT NULL COMMENT '参数所属位置，标记请求入口中的参数化数据',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `parent_key` varchar(128) DEFAULT NULL COMMENT '父级key',
  `param_seq` bigint(20) DEFAULT NULL COMMENT '创建时间戳',
  PRIMARY KEY (`id`),
  KEY `idx_scene_id` (`scene_id`)
) ENGINE=InnoDB AUTO_INCREMENT=475 DEFAULT CHARSET=utf8mb4 COMMENT='MOCK响应参数数据表';

-- htestauto.standard_mock_rule definition

CREATE TABLE `standard_mock_rule` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `scene_id` bigint(20) NOT NULL COMMENT '场景ID',
  `type` varchar(32) DEFAULT '' COMMENT '类型：req_header, req_cookie, req_query, req_path, req_body, rsp_header, rsp_cookie, rsp_body',
  `param` varchar(50) NOT NULL DEFAULT '' COMMENT '规则入参',
  `operation` varchar(50) NOT NULL DEFAULT '' COMMENT '操作符',
  `value` varchar(2048) DEFAULT NULL COMMENT '预期值',
  `function` varchar(50) NOT NULL DEFAULT '' COMMENT '函数',
  `function_param` varchar(100) NOT NULL DEFAULT '' COMMENT '函数值，多值以逗号分隔',
  `conjunction` varchar(50) DEFAULT NULL COMMENT '链接符',
  `parent_id` varchar(50) NOT NULL DEFAULT '' COMMENT '主键父ID',
  `sort` tinyint(3) unsigned NOT NULL COMMENT '二级排序',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `uuid` varchar(50) DEFAULT NULL COMMENT '前端UUID',
  PRIMARY KEY (`id`),
  KEY `idx_scene_id` (`scene_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=328 DEFAULT CHARSET=utf8mb4 COMMENT='MOCK策略-场景规则表';

-- htestauto.standard_mock_rule_config definition

CREATE TABLE `standard_mock_rule_config` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(255) NOT NULL COMMENT '名称',
  `type` varchar(20) NOT NULL COMMENT '类型：req_header, req_path, req_query, req_body',
  `rule_function` varchar(25) NOT NULL DEFAULT '' COMMENT '函数名',
  `input_param` varchar(25) DEFAULT NULL COMMENT '函数入参Demo',
  `function_type` varchar(25) DEFAULT NULL COMMENT '函数类型',
  `is_del` int(2) DEFAULT '0' COMMENT '是否删除：0-不删除，1-删除',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `type_column` varchar(25) NOT NULL DEFAULT '' COMMENT '列类型',
  `input_type` varchar(20) DEFAULT NULL COMMENT '函数值类型',
  `is_required` varchar(20) DEFAULT NULL COMMENT '函数值是否必填',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=118 DEFAULT CHARSET=utf8mb4 COMMENT='MOCK策略-场景规配置则表';

-- htestauto.standard_mock_rule_resp definition

CREATE TABLE `standard_mock_rule_resp` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `scene_id` bigint(20) NOT NULL COMMENT '场景ID',
  `header` varchar(512) DEFAULT NULL COMMENT '响应请求头',
  `body` mediumtext COMMENT '解析后的响应',
  `description` varchar(255) DEFAULT NULL COMMENT '描述',
  `is_del` int(2) DEFAULT '0' COMMENT '是否删除：0-不删除，1-删除',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_scene_id` (`scene_id`)
) ENGINE=InnoDB AUTO_INCREMENT=33 DEFAULT CHARSET=utf8mb4 COMMENT='MOCK场景-规则表达式及应答参数表';

-- htestauto.standard_mock_scene definition

CREATE TABLE `standard_mock_scene` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `interface_id` bigint(20) NOT NULL COMMENT '接口ID',
  `scene` varchar(255) NOT NULL COMMENT '使用场景',
  `priority` int(4) DEFAULT '1' COMMENT '优先级',
  `source` int(2) NOT NULL DEFAULT '0' COMMENT '响应来源，0:API平台|1:自定义',
  `entity_id` varchar(64) DEFAULT NULL COMMENT '响应接口ID，如：apicenter平台apiId',
  `entity_version` varchar(16) DEFAULT NULL COMMENT '响应接口版本',
  `entry_id` bigint(20) DEFAULT NULL COMMENT '请求入口ID',
  `switch_flag` int(2) NOT NULL DEFAULT '1' COMMENT 'mock开关：1-开启，0-关闭',
  `status_code` int(11) DEFAULT '200' COMMENT '状态码',
  `is_timeout` int(2) DEFAULT '0' COMMENT '是否超时：1-是，0-否',
  `timeout` bigint(20) DEFAULT NULL COMMENT '超时时间(s)',
  `notice_flag` int(2) NOT NULL DEFAULT '1' COMMENT 'mock变更通知开关：1-开启，0-关闭',
  `noticer` varchar(255) DEFAULT NULL COMMENT '关注人，多个关注人用逗号分割',
  `description` varchar(255) DEFAULT NULL COMMENT '描述',
  `is_del` int(2) DEFAULT '0' COMMENT '是否删除：0-不删除，1-删除',
  `owner` varchar(20) NOT NULL COMMENT '负责人中文名',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `rule_template` text COMMENT '场景规则表达式',
  PRIMARY KEY (`id`),
  KEY `idx_interface_id` (`interface_id`)
) ENGINE=InnoDB AUTO_INCREMENT=55 DEFAULT CHARSET=utf8mb4 COMMENT='MOCK接口场景配置表';

-- htestauto.task_case definition

CREATE TABLE `task_case` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` bigint(20) NOT NULL COMMENT '任务ID',
  `case_id` bigint(20) NOT NULL COMMENT '用例ID',
  `source` int(2) NOT NULL DEFAULT '1' COMMENT '用例来源：1-新增, 2-复用',
  `created_by` varchar(20) NOT NULL COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL COMMENT '更新人中文名',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `status` int(2) DEFAULT NULL COMMENT '任务与用例关联状态：0-初始化, 1-待维护, 2-已维护',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_case_id` (`case_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4302 DEFAULT CHARSET=utf8mb4 COMMENT='任务-用例设计表';


-- htestauto.task_case_run definition

CREATE TABLE `task_case_run` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` bigint(20) NOT NULL COMMENT '任务ID',
  `case_id` bigint(20) NOT NULL COMMENT '用例ID',
  `case_type` int(2) NOT NULL DEFAULT '1' COMMENT '用例类别：1-单用例, 2-流程用例, 3-子用例',
  `last_run_log_id` bigint(20) DEFAULT NULL COMMENT '最新执行记录ID，取自task_case_run_log表ID',
  `run_times` int(4) DEFAULT NULL COMMENT '执行次数',
  `run_env` varchar(10) DEFAULT NULL COMMENT '执行环境：DEV, SIT, PRE, PROD',
  `run_status` int(2) NOT NULL DEFAULT '1' COMMENT '执行状态：1-未执行, 2-排队中, 3-执行中, 4-执行成功, 5-执行失败',
  `run_duration` bigint(20) DEFAULT NULL COMMENT '执行耗时（ms）',
  `run_start` bigint(13) DEFAULT NULL COMMENT '执行开始时间,ms',
  `run_end` bigint(13) DEFAULT NULL COMMENT '执行结束时间,ms',
  `run_by` varchar(20) NOT NULL DEFAULT '' COMMENT '执行人中文名',
  `run_result` text COMMENT '执行结果说明',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `fail_type` int(2) DEFAULT NULL COMMENT '失败原因类型',
  `fail_result` varchar(256) DEFAULT NULL COMMENT '失败原因描述',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_case_id` (`case_id`),
  KEY `idx_last_run_log_id` (`last_run_log_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3059224 DEFAULT CHARSET=utf8mb4 COMMENT='用例执行信息表-最新执行记录';


-- htestauto.task_case_run_log definition

CREATE TABLE `task_case_run_log` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` bigint(20) NOT NULL COMMENT '任务ID',
  `case_id` bigint(20) NOT NULL COMMENT '用例ID',
  `parent_run_log_id` bigint(20) DEFAULT NULL COMMENT '父执行ID，子用例对应的task_case_run_log父用例执行记录ID',
  `run_env` varchar(16) NOT NULL DEFAULT '' COMMENT '执行环境：DEV, SIT, PRE, PROD',
  `run_status` int(2) NOT NULL DEFAULT '1' COMMENT '执行状态：1-未执行, 2-排队中, 3-执行中, 4-执行成功, 5-执行失败',
  `run_duration` bigint(20) DEFAULT NULL COMMENT '执行耗时（ms）',
  `run_start` bigint(13) DEFAULT NULL COMMENT '执行开始时间',
  `run_end` bigint(13) DEFAULT NULL COMMENT '执行结束时间',
  `run_by` varchar(20) DEFAULT NULL COMMENT '执行人中文名',
  `run_result` text COMMENT '执行结果说明',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_case_id` (`case_id`),
  KEY `idx_parent_run_log_id` (`parent_run_log_id`)
) ENGINE=InnoDB AUTO_INCREMENT=57349 DEFAULT CHARSET=utf8mb4 COMMENT='用例执行记录表';


-- htestauto.task_entity definition

CREATE TABLE `task_entity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` bigint(20) NOT NULL COMMENT '任务ID',
  `type` int(2) NOT NULL DEFAULT '2' COMMENT '实体类型：2-web模板',
  `entity_id` bigint(20) NOT NULL COMMENT '实体ID',
  `source` int(2) NOT NULL DEFAULT '1' COMMENT '模板来源：1-新增, 2-复用',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_task_type` (`task_id`,`type`)
) ENGINE=InnoDB AUTO_INCREMENT=67 DEFAULT CHARSET=utf8mb4 COMMENT='任务-模板设计表';

-- htestauto.test_agent definition

CREATE TABLE `test_agent` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `ip_address` varchar(128) NOT NULL COMMENT '执行机IP地址',
  `ip_port` varchar(16) NOT NULL COMMENT '执行机port',
  `login_name` varchar(128) DEFAULT NULL COMMENT '当前登录账号',
  `password` varchar(128) DEFAULT NULL COMMENT '当前登录密码',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `status` int(2) NOT NULL COMMENT '状态：0-离线、1-空闲、2-忙碌',
  `group` int(2) DEFAULT '0' COMMENT '0-调试用的机器，1-非调试用机器',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COMMENT='执行机信息';


-- htestauto.test_entity definition

CREATE TABLE `test_entity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `type` int(2) NOT NULL DEFAULT '1' COMMENT '类型：1-API、2-WEB、3-DBS、4-APP',
  `key` varchar(64) NOT NULL DEFAULT '' COMMENT '接口ID（来源于apicenter）、模板ID（系统生成）',
  `name` varchar(256) NOT NULL DEFAULT '' COMMENT '接口名称、模板名称',
  `method` varchar(16) DEFAULT NULL COMMENT '接口方法，POST/GET/PUT/DELETE',
  `path` varchar(256) DEFAULT NULL COMMENT '接口路径',
  `version` varchar(10) NOT NULL DEFAULT '' COMMENT '版本',
  `status` varchar(20) NOT NULL DEFAULT 'NEW' COMMENT '状态：接口状态（来源于apicenter）、模板状态（NEW-新建、DESIGN-设计中、ONLINE-已发布、OFFLINE-已下线、ABANDONED-已废弃）',
  `app_name` varchar(64) NOT NULL DEFAULT '' COMMENT '所属应用',
  `scope_id` varchar(64) DEFAULT NULL COMMENT '测试模块ID，来源于HTestOne测试模块ID',
  `script_type` varchar(20) DEFAULT NULL COMMENT '脚本语言：python、sql',
  `exec_engine` varchar(20) DEFAULT NULL COMMENT '执行引擎：playwright、selenium',
  `content` mediumtext COMMENT '接口信息json数据',
  `description` text COMMENT '描述',
  `oss_file` varchar(350) DEFAULT NULL COMMENT 'OSS桶文件地址（接口定义JSON文件、模板定义JSON文件）',
  `owner` varchar(20) DEFAULT NULL COMMENT '负责人中文名',
  `org` varchar(50) DEFAULT NULL COMMENT '负责组中文名，如：风险中台测试组',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `api_content` mediumtext COMMENT '接口信息，自定义的格式',
  PRIMARY KEY (`id`),
  KEY `idx_type_key_version` (`type`,`key`,`version`)
) ENGINE=InnoDB AUTO_INCREMENT=442 DEFAULT CHARSET=utf8mb4 COMMENT='测试对象表';

-- htestauto.test_section definition

CREATE TABLE `test_section` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `entity_id` bigint(20) NOT NULL COMMENT '模板ID',
  `sort` int(4) NOT NULL COMMENT '模板片段排序',
  `status` int(2) NOT NULL DEFAULT '1' COMMENT '状态：0-禁用、1-启用',
  `name` varchar(64) NOT NULL COMMENT '片段名称',
  `key` varchar(64) NOT NULL DEFAULT '' COMMENT '片段KEY（系统生成SEC_xxxxx）',
  `description` varchar(128) NOT NULL DEFAULT '' COMMENT '详细描述',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_key` (`key`),
  KEY `idx_entity_id` (`entity_id`),
  KEY `idx_entity_id_status` (`entity_id`,`status`)
) ENGINE=InnoDB AUTO_INCREMENT=85 DEFAULT CHARSET=utf8mb4 COMMENT='测试模板-内容片段表';


-- htestauto.test_section_step definition

CREATE TABLE `test_section_step` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `section_id` bigint(20) DEFAULT NULL COMMENT '片段ID',
  `name` varchar(64) NOT NULL COMMENT '步骤名称',
  `status` int(2) NOT NULL DEFAULT '1' COMMENT '状态：0-禁用、1-启用',
  `key` varchar(64) NOT NULL DEFAULT '' COMMENT '步骤KEY（系统生成STEP_xxxxx）',
  `type` int(2) NOT NULL DEFAULT '0' COMMENT '实现方式：0-引用关键字、1-调用函数，2-自定义脚本',
  `keyword` varchar(16) NOT NULL DEFAULT '' COMMENT '关键字|函数取name,自定义脚本取keyword标识',
  `keyword_id` bigint(20) DEFAULT NULL COMMENT '内置方法ID，内置函数组子函数ID',
  `code_detail` text COMMENT '实现代码',
  `sort` int(4) NOT NULL COMMENT '步骤排序',
  `description` varchar(128) NOT NULL DEFAULT '' COMMENT '详细描述',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `assert_type` int(2) NOT NULL DEFAULT '0' COMMENT '0-一般、1-传值、2-断言，默认为一般',
  PRIMARY KEY (`id`),
  KEY `idx_key` (`key`),
  KEY `idx_section_id` (`section_id`),
  KEY `idx_section_id_status` (`section_id`,`status`)
) ENGINE=InnoDB AUTO_INCREMENT=249 DEFAULT CHARSET=utf8mb4 COMMENT='测试模板-内容片段-步骤表';

-- htestauto.test_section_step_field definition

CREATE TABLE `test_section_step_field` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `step_id` bigint(20) NOT NULL COMMENT '步骤ID',
  `field_id` bigint(20) DEFAULT NULL COMMENT '字段表id|自定义则系统生成',
  `parameterized` int(2) NOT NULL DEFAULT '0' COMMENT '是否参数化：0-否、1-是',
  `value` varchar(512) NOT NULL DEFAULT '' COMMENT '参数化-否:参数值|是:参数名',
  `extra` text COMMENT '扩展字段',
  `description` varchar(128) NOT NULL DEFAULT '' COMMENT '详细描述',
  `created_by` varchar(20) NOT NULL DEFAULT '' COMMENT '创建人中文名',
  `updated_by` varchar(20) NOT NULL DEFAULT '' COMMENT '更新人中文名',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_field_id` (`field_id`),
  KEY `idx_step_id` (`step_id`)
) ENGINE=InnoDB AUTO_INCREMENT=536 DEFAULT CHARSET=utf8mb4 COMMENT='步骤参数表';

