package cn.caijiajia.htestcoverage.enums;

import lombok.Getter;

/**
 * @author weiwenzhe
 * @date 2020/5/21
 */
@Getter
public enum ErrorResponseEnum {
    /**
     * 创建应用失败
     */
    CREATE_APPLICATION_FAILED(4001, "应用创建失败"),
    /**
     * 制品未找到
     */
    PRODUCT_NOT_FOUND(4002, "制品未找到"),
    /**
     * 暂不支持该部署策略
     */
    DEPLOY_POLICY_NOT_SUPPORT(4003, "暂不支持该部署策略"),
    /**
     * 未找到部署策略
     */
    DEPLOY_POLICY_NOT_FOUND(4004, "未找到部署策略"),
    /**
     * 未找到部署组
     */
    DEPLOY_GROUP_NOT_FOUND(4005, "部署组未找到"),
    /**
     * JOB已达最大排队数
     */
    MAXIMUM_PENDING_PIPELINE_JOB(4006, "当前流水线已达最大触发数，请等待或取消排队中的流水线"),

    /**
     * 未找到应用注册信息
     */
    APPLICATION_AUTHPP_REGISTER_INFO_NOT_FOUND(4007, "未找到应用注册信息"),

    /**
     * 流水线不存在
     */
    PIPELINE_NOT_FOUND(4008, "流水线不存在"),

    /**
     * 获取分布式锁失败
     */
    GET_DISTRIBUTE_LOCK_FAILED(4009, "获取分布式锁失败"),

    /**
     * 触发流水线失败
     */
    TRIGGER_PIPELINE_FAILED(4010, "触发流水线失败"),

    /**
     * 无效的Token
     */
    REQUEST_TOKEN_ILLEGAL(4011, "无效的Token"),

    /**
     * 访问被拒绝
     */
    ACCESS_DENIED(4012, "访问被拒绝"),

    /**
     * 流水线参数类型不支持
     */
    PIPELINE_PARAM_TYPE_NOT_SUPPORT(4013, "流水线参数类型不支持"),

    /**
     * 流水线参数类型不支持
     */
    PIPELINE_IS_RUNNING(4014, "当前流水线正在运行，请结束或等待当前流水线运行完成"),

    /**
     * 传入的env字段不在定义中
     */
    ENV_NOT_SUPPORT(4015, "此环境不支持"),

    /**
     * 应用版本未找到
     */
    VERSION_NOT_FOUND(4016, "应用版本未找到"),

    /**
     * 应用不存在
     */
    APP_NOT_EXIST(4017, "应用未找到"),

    /**
     * 制品仓库配置未找到
     */
    PRODUCT_REPO_CONFIG_NOT_FOUND(4018, "制品仓库配置未找到"),

    /**
     * 代码仓库配置错误
     */
    CODE_REPO_PARAM_ERROR(4019, "请检查代码仓库参数"),

    /**
     * 获取集群信息异常
     */
    GET_CLUSTER_INFO_ERROR(4020, "获取集群信息异常，请稍后重试"),

    /**
     * 获取部署serverIP异常
     */
    GET_DEPLOY_SERVER_IP_ERROR(4021, "获取部署serverIP异常，请检查配置"),

    /**
     * 测试覆盖率文件未找到
     */
    JACOCO_EXEC_FILE_NOT_FOUND(4022, "测试覆盖率相关文件未找到"),

    /**
     * 文件操作异常
     */
    FILE_OPERATION_ERROR(4023, "文件操作异常"),
    /**
     * 生成测试报告异常
     */
    GEN_TEST_REPORT_ERROR(4024, "生成测试报告异常"),

    /**
     * 流水线模板不存在
     */
    PIPELINE_TEMPLATE_VERSION_NOT_FOUND(4025, "流水线模板不存在"),
    /**
     * 流水线创建异常
     */
    CREATE_PIPELINE_ERROR(4026, "流水线创建异常"),
    /**
     * job name重复
     */
    JOB_NAME_DUPLICATION(4027, "job name重复"),
    /**
     * job不存在
     */
    JOB_NOT_EXITS(4028, "Job不存在"),
    /**
     * 分析正在运行
     */
    CODE_ANALYSIS_PROCESSING(4029, "分析正在运行，请勿重复触发"),
    /**
     * 上线计划类型不匹配
     */
    ILLEGAL_RELEASE_TYPE(4030, "当前上线窗口不可发布"),
    /**
     * 上线计划已存在
     */
    RELEASE_PLAN_NAME_DUPLICATED(4031, "上线计划名称重复"),
    /**
     * 资源不存在
     */
    KUBERNETES_RESOURCE_NOT_FOUND(4031, "集群 - [%s] 资源 - [%s] 不存在"),
    /**
     * 操作人信息不存在
     */
    NO_OPERATOR_INFO(4032, "操作人信息不存在"),

    /**
     * 代码分析中不可查看报告
     */
    QUALITY_MEASURE_NOT_SHOW_WHEN_ANALYSIS(4033, "正在代码分析中，请稍后查看报告"),

    /**
     * 制品下载链接生成失败
     */
    CLIENT_PRODUCT_DOWNLOAD_URL_GEN_FAILED(4034, "制品下载链接生成失败"),

    /**
     * 应用类型配置未找到
     */
    APP_TYPE_CONF_NOT_FOUND(4034, "制品下载链接生成失败"),

    /**
     * 集群未找到
     */
    CLUSTER_NOT_FOUND(4035, "集群未找到"),

    /**
     * knative route 未找到
     */
    KNATIVE_ROUTE_NOT_FOUND(4036, "Knative route not found"),

    /**
     * knative route 更新异常
     */
    KNATIVE_ROUTE_UPDATE_ERROR(4037, "Knative route update error"),

    /**
     * knative kpa 更新异常
     */
    KNATIVE_KPA_UPDATE_ERROR(4038, "Knative kpa update error"),

    /**
     * 制品创建人和更新人是同一人
     */
    SAME_PERSON_UPDATE_PRODUCT_STATUS_ERROR(4039, "制品创建人和更新人不能是同一人，请联系其他人员更新制品状态"),

    /**
     * 上线窗口不支持应用类型
     */
    RELEASE_WINDOW_NOT_SUPPORT_APP_TYPE(4040, "上线窗口不支持当前应用类型"),


    MINIPROGRAM_FRESH_PRODUCT_NOT_FOUND(4042, "小程序该类型的制品信息未找到"),

    /**
     * jira issue 状态转换异常
     */
    JIRA_ISSUE_STATUS_TRANSITION_ERROR(4041, "Jira Issue状态转换异常"),

    /**
     * 增量覆盖率，重复任务
     */
    INCREMENTAL_DUPLICATE_TASK(6001, "有进行中的相同增量覆盖率统计任务，请稍后再试");


    private final int code;
    private final String message;

    ErrorResponseEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

}
