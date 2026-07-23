package cn.caijiajia.htestcoverage.constant;

import cn.caijiajia.htestcoverage.enums.ProductStatusEnum;
import com.google.common.collect.Lists;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author liyuhong
 * @description: 通用常量
 * @date 2020-04-02 18:23
 **/
public class CommonConstants {
    /**
     * 1-锁定
     */
    public static final Integer TRIGGER_LOCK_TRUE = 1;

    /**
     * 1-已经合过master
     */
    public static final Integer CODE_MERGED = 1;

    /**
     * 2-手动合并master
     */
    public static final Integer CODE_MERGED_MANUAL = 2;

    /**
     * 3-代码已回滚
     */
    public static final Integer CODE_ROLL_BACK = 3;

    /**
     * 4-代码手动已回滚
     */
    public static final Integer CODE_ROLL_BACK_MANUAL = 4;


    /**
     * 0-非锁定
     */
    public static final Integer TRIGGER_LOCK_FALSE = 0;

    /**
     * 领域root节点ID
     */
    public static final Long PARENT_ID_ROOT = 0L;

    /**
     * 领域最大层级数
     */
    public static final Integer DOMAIN_MAX_LEVEL = 10;

    /**
     * 删除标识
     */
    public static final Integer DELETE_SIGN = 1;

    /**
     * 启用标识
     */
    public static final Integer ABLE_SIGN = 0;

    /**
     * jenkins-file place holder
     */
    public static final String JENKINS_FILE_PLACE_HOLDER_APPNAME = "{{appName}}";

    public static final String JENKINS_FILE_PLACE_HOLDER_ENV = "{{envType}}";

    public static final String JENKINS_FILE_PLACE_HOLDER_APPTYPE = "{{appType}}";

    public static final String JENKINS_FILE_PLACE_HOLDER_BCDSURL = "{{bcdsUrl}}";


    /**
     * 查询流水参数时用
     */
    public static final String isNullColumn = "default_value";

    /**
     * jenkins返回数据code
     */
    public static final String NOT_FOUND_CODE = "404";

    /**
     * 用于处理jenkins返回时间格式
     */
    public static final String SIGN = ".";

    /**
     * jenkins模版job名称
     */
    public static final String JENKINS_TEMPLATE_JOB_NAME = "template";

    /**
     * 用于拼接模糊查询
     */
    public static final String like = "%";

    /**
     * 用于判断jenkins接口返回step信息是不是有下游构建动作
     */
    public static final String NODE_DOWNSTREAM_BUILD_ACTION = "io.jenkins.blueocean.listeners.NodeDownstreamBuildAction";

    /**
     * 请求成功code
     */
    public static final int HTTP_STATUS_SUCCESS = 200;

    /**
     * 请求失败code
     */
    public static final int HTTP_STATUS_CLIENT_ERROR = 400;

    /**
     * 日志内容起始读取的大小限制(10KB)
     */
    public static final int LOG_START_SIZE_LIMIT = 10 * 1024;

    /**
     * authpp应用资源平台CODE
     */
    public static final String APPLICATION_AUTHPP_RESOURCE_SAAS_CODE = "shuhe";

    /**
     * authpp应用资源类型CODE
     */
    public static final String APPLICATION_AUTHPP_RESOURCE_TYPE_CODE = "project";

    /**
     * authpp应用资源类型SUB_CODE
     */
    public static final String APPLICATION_AUTHPP_RESOURCE_TYPE_SUB_CODE = "APP";

    /**
     * 查询jenkins stage/step时如果没有返回空
     */
    public static final String EMPTY_JSONARRAY = "[]";

    /**
     * 摩卡ali vpc code
     */
    public static final String REGISTRYPLUS_ALI_VPC = "aliLatteVPC";

    /**
     * 集群部署组分割符 eg:ali_bj_dev_01:a
     */
    public static final String SPLIT_SIGN = ":";

    /**
     * 逗号分隔符
     */
    public static final String COMMA_SPLIT_SIGN = ":";


    /**
     * 默认路由占比
     */
    public static final String DEFAULT_WATCH_RATIO = "10";

    /**
     * 默认观察时间
     */
    public static final String DEFAULT_WATCH_LOG_TIME = "1";

    /**
     * 部署全部集群常量
     */
    public static final List<String> ALL_CLUSTER_AND_GROUP_TYPES = Lists.newArrayList("ALL", "*");

    public static final String BASE_COMMIT = "init";

    public static final String MASTER_CHECK_SUCCESS = "SUCCESS";

    public static final String MASTER_CHECK_FAILURE = "FAILURE";

    public static final String BCDS_TEMP_FETURE_PREFIX = "bettercds_temp_";

    public static final String LIKE_SIGN = "%";

    /**
     * 生产环境可以部署的制品
     */
    public static final List<String> OPTIONAL_DEPOYED_PRODUCT = Lists.newArrayList(ProductStatusEnum.PUBLISHABLE.getName(), ProductStatusEnum.DEPLOYED.getName(), ProductStatusEnum.VERIFIED.getName());
    /**
     * 仅可部署的制品
     */
    public static final List<String> OPTIONAL_DEPOYED_ONLY_PRODUCT = Lists.newArrayList(ProductStatusEnum.DEPLOYED.getName(), ProductStatusEnum.VERIFIED.getName());

    /**
     * 不需要生产覆盖率的应用类型
     */
    public static final List<String> NOT_JACOCO_APP_TYPE = Lists.newArrayList("ui", "UI", "h5");

    /**
     * 校验-合并master
     */
    public static final String CHECK_TYPE_MERGE = "merge";
    /**
     * 校验-部署
     */
    public static final String CHECK_TYPE_DEPLOY = "deploy";

    /**
     * 校验-流水线
     */
    public static final String CHECK_TYPE_PIPELINE = "pipeline";

    public static final String INIT_JOB_BUILD_NUMBER = "10000";

    /**
     * 路由占比总和
     */
    public static final BigDecimal ROUTE_TOTAL = new BigDecimal(100);

    public static final String PIPELINE_RUNTIME_KEY_DEPLOY_GROUP = "deployGroup";

    public static final String PIPELINE_RUNTIME_KEY_DEPLOY_DESC = "deployDesc";

    /**
     * 微环境标识-旧（待下线）
     */
    public static final String PIPELINE_RUNTIME_KEY_SUB_ENV = "subEnv";
    /**
     * 微环境标识-新
     */
    public static final String PIPELINE_RUNTIME_KEY_MICRO_ENV = "microEnv";

    public static final String PIPELINE_RUNTIME_KEY_NEXT_PRODUCT_VERSION = "productVersion";

    public static final String JENKINS_FILE_PLACE_HOLDER_BCDS_URL = "{{bcdsUrl}}";

    public static final String EXCHANGE_DEPLOYMENT_FINAL_EVENT = "bettercds.exchange.deploymentFinalEvent";

    /**
     * 代码变更影响内容消息exchange
     */
    public static final String EXCHANGE_CODE_CHANGE_ANALYSIS_EFFECT_EVENT = "bettercds.exchange.codeChangeAnalysisEffectEvent";

    public static final String EXCHANGE_DEPLOYMENT_FINAL_MERGE_MASTER_EXCHANGE = "bettercds.exchange.noticeMergeMaster";

    public static final String EXCHANGE_DEPLOYMENT_FINAL_MERGE_MASTER_TRIGGER = "bettercds_deploy_sucess_and_merge_master";

    /**
     * 跨环境调用
     */
    public static final String REGISTRYPLUS_APP = "registryplus/apps";
    public static final String REGISTRYPLUS_SUB_ENVS = "registryplus/sub-envs";
    public static final String REGISTRYPLUS_SUB_ENV_APP = "registryplus/sub-env-apps";
    public static final String ADD_GATEWAYPLUS_SUB_ENV_USERS = "gatewayconf/mgr/v2/subenv/user";
    public static final String DELETE_GATEWAYPLUS_SUB_ENV_USERS = "gatewayconf/mgr/v2/subenv/user";
    public static final String GET_GATEWAYPLUS_SUB_ENV_USERS = "gatewayconf/mgr/v2/subenv/users";

    public static final String JACOCO_BASE_URL = "htestcoverage/jacoco/generate";
    public static final String BETTERCDS_BASE_URL = "bettercds/generic/forward";
    public static final String BETTERCDS_ACK_URL = "bettercds/ack";

    public static final String BETTERCDS_AUTO_TEST_BASE_URL = "bettercds/auto-test";

    public static final String JACOCO_SYMBOL = "open";
    public static final String HORIZONTAL_BAR = "-";
    public static final String REQ = "REQ";
    public static final String SLASH = "/";
    public static final String PERCENT_SIGN = "%";
    public static final String HASHTAG = "#";

    public static final String SPRINGBOOT = "springboot";
    public static final String SPRINGBOOTMGR = "springbootmgr";

    /**
     * 应用名称Key
     */
    public final static String APP_NAME = "appName";

    /**
     * 关联IdKey
     */
    public final static String RELATION_ID = "relationId";

    /**
     * 关联类型Key
     */
    public final static String RELATION_TYPE = "relationType";

    /**
     * 分析IdKey
     */
    public final static String ANALYSIS_ID = "analysisId";

    /**
     * 环境Key
     */
    public final static String ENV = "env";

    /**
     * 业务类型Key
     */
    public final static String BIZ_TYPE = "bizType";

    /**
     * 调用链存储路径
     */
    public final static String CALL_GRAPH_FOLDER = "call-graph";

    /**
     * 安卓制品类型: zip
     */
    public static final String ANDROID_PRODUCT_TYPE_ZIP = ".zip";
    /**
     * 安卓制品类型: apk
     */
    public static final String ANDROID_PRODUCT_TYPE_APK = ".apk";

    /**
     * ios制品类型: ipa
     */
    public static final String IOS_PRODUCT_TYPE_PLIST = ".plist";
    /**
     * 流水线参数jira issue id
     */
    public static final String PIPELINE_RUNTIME_PARAM_KEY_JIRA_ISSUE_ID = "jiraIssueId";

    /**
     * 生产环境可以部署的制品
     */
    public static final List<String> DEPLOYABLE_PRODUCT_VERSION = Lists.newArrayList(
            ProductStatusEnum.INIT.getName(),
            ProductStatusEnum.TEST_CANCEL.getName(),
            ProductStatusEnum.MANUAL_SMOKE_TESTING.getName(),
            ProductStatusEnum.PUBLISHABLE.getName(),
            ProductStatusEnum.DEPLOYED.getName(),
            ProductStatusEnum.VERIFIED.getName());

    public static final String REJECTION_PRODUCT_DESC = "自动化测试打回";

    /**
     * 送测申请评审中code 10132
     */
    public static final String FROM_TEST = "10132";

    /**
     * 测试中code 10017
     */
    public static final String TO_TEST = "10017";

    /**
     * httpAgent proxy path
     */
    public static final String HTTP_AGENT_PROXY_PATH = "/httpagent/proxy";

    /**
     * 应用全局仓库参数key
     */
    public static final String APP_PARAM_KEY_REPO = "repo";

    /**
     * 应用全局gitlabName参数key
     */
    public static final String APP_PARAM_KEY_GITLAB_NAME = "gitlabName";

    /**
     * 应用全局参数强制预发部署参数key
     */
    public static final String APP_PARAM_KEY_FORCE_PRE_DEPLOY = "forcePreDeploy";

    /**
     * 仓库操作
     */
    public static final String NEXUS_SUB_V1_REPOSITORIES = "/service/rest/v1/repositories";

    /**
     * maven hosted仓库操作
     */
    public static final String NEXUS_SUB_V1_REPOSITORIES_MAVEN_HOSTED = "/service/rest/v1/repositories/maven/hosted";


    /**
     * maven group仓库操作
     */
    public static final String NEXUS_SUB_V1_REPOSITORIES_MAVEN_GROUP = "/service/rest/v1/repositories/maven/group";
    /**
     * raw hosted仓库操作
     */
    public static final String NEXUS_SUB_V1_REPOSITORIES_RAW_HOSTED = "/service/rest/v1/repositories/raw/hosted";
    /**
     * 阿里云CRD Group
     */
    public static final String ALI_CRD_GROUP = "autoscaling.alibabacloud.com";
    /**
     * 阿里云CRD Version
     */
    public static final String ALI_CRD_VERSION = "v1beta1";
    /**
     * 阿里云CRD cronHPA的复数名词
     */
    public static final String ALI_CRD_CRONPHA_PLURAL = "cronhorizontalpodautoscalers";

    /**
     * 安卓加固渠道下拉框的全选 key
     */
    public static final String ANDROID_ALL_CHANNEL = "ALL";
    /**
     * 安卓加固渠道下拉框的全选 名称
     */
    public static final String ANDROID_ALL_CHANNEL_NAME = "所有渠道";

    /**
     * 安卓默认加固渠道, 用于生产包验证
     */
    public static final String ANDROID_OFFICIAL_SITE = "officialSite";

    public static final String NEW_LINE = "\n";

    /**
     * 梆梆加固配置文件各渠道前缀
     */
    public static final String BANGBANG_CHANNEL = "CHANNEL_ID";

    /**
     * Knative部署
     */
    public static final String DEPLOY_TRIGGER_TYPE_KNATIVE = "knative";

    /**
     * 校验更新制品状态开关参数key
     */
    public static final String APP_PARAM_UPDATE_PRODUCT_STATUS_CHECK = "updateProductStatusCheck";

    /**
     * 应用GPU显存参数
     */
    public static final String APP_PARAM_GPU_VRAM_LIMIT = "gpuVramLimit";

    /**
     * knative应用节点调度策略参数
     */
    public static final String APP_PARAM_SELECT_NODE_POLICY = "selectNodePolicy";


    /**
     * 组件基本信息更新事件
     */
    public static final String EXCHANGE_COMPONENT_INFO_UPDATE_EVENT = "bettercds.exchange.componentInfoUpdate";

    /**
     * 流水线运行参数 - 部署集群
     */
    public static final String PIPELINE_RUNTIME_DEPLOY_CLUSTER = "deployCluster";

    /**
     * 系统事件Exchange
     */
    public static final String EXCHANGE_SYSTEM_EVENT = "bettercds.exchange.sysEvent";

    /**
     * 系统事件用户名
     */
    public static final String SYS_USER = "SYS";

    /**
     * 系统事件用户UID
     */
    public static final String SYS_USER_UID = "SYS-UID";

    /**
     * 通用日期格式
     */
    public static final String COMMON_DATE_FORMAT = "yyyy-MM-dd";

    /**
     * 提测单变更分析配置名称
     */
    public static final String STORY_TEST_CHANGE_EFFECT = "changeEffect";

    /**
     * httpHeader: Content-Length
     */
    public static final String CONTENT_LENGTH = "Content-Length";

    /**
     * 应用集群准入配置key
     */
    public static final String CONFIG_KEY_APP_CLUSTER_DEPLOY_ACCESS = "bettercds_app_cluster_deploy_access";

    /**
     * 空格
     */
    public static final String BLANK_STR = " ";

    /**
     * 应用集群准入配置key
     */
    public static final String CONFIG_KEY_APP_CLUSTER_DEPLOY_DENY = "bettercds_app_cluster_deploy_deny";

    /**
     * 应用行政组path label key
     */
    public static final String APP_ORG_GROUP_PATH_LABEL_ATTR_KEY = "pathLabel";

    /**
     * 应用行政组path id
     */
    public static final String APP_ORG_GROUP_PATH_ID_ATTR_KEY = "pathId";

    /**
     * 应用行政组manger id
     */
    public static final String APP_ORG_GROUP_MANAGER_ID_ATTR_KEY = "managerId";

    /**
     * BCDS系统code
     */
    public static final String BCSD_SYS_CODE = "BCDS";

    /**
     * Story状态翻转通知模板参数storyId
     */
    public static final String JIRA_STORY_TRANSFER_NOTICE_PARAMS_STORY_ID = "storyId";

    /**
     * Story状态翻转通知模板参数currentStatus
     */
    public static final String JIRA_STORY_TRANSFER_NOTICE_PARAMS_CURRENT_STATUS = "currentStatus";

    /**
     * Story状态翻转通知模板参数exceptStatus
     */
    public static final String JIRA_STORY_TRANSFER_NOTICE_PARAMS_EXCEPT_STATUS = "exceptStatus";

    /**
     * Story状态翻转通知模板参数summary
     */
    public static final String JIRA_STORY_TRANSFER_NOTICE_PARAMS_SUMMARY = "summary";


    /**
     * Java 文件扩展名常量
     */
    public static final String JAVA_FILE_EXTENSION = "java";

    /**
     * 冒号分隔符常量
     */
    public static final String COLON_SEPARATOR = ":";

    /**
     * 逗号分隔符常量
     */
    public static final String COMMA_SEPARATOR = ",";

    /**
     * 空格分隔符常量
     */
    public static final String SPACE_SEPARATOR = " ";

    /**
     * 左括号分隔符常量
     */
    public static final String LEFT_PARENTHESIS_SEPARATOR = "(";

    /**
     * 左中括号
     */
    public static final String LEFT_BRACKET = "{";

    /**
     * 右中括号
     */
    public static final String RIGHT_BRACKET = "}";

    /**
     * 右括号分隔符常量
     */
    public static final String RIGHT_PARENTHESIS_SEPARATOR = ")";

    /**
     * 点号分隔符常量
     */
    public static final String DOT_PARENTHESIS_SEPARATOR = ".";

    /**
     * Tab分隔
     */
    public static final String TAB_SEPARATOR = "\t";

    /**
     * 下划线
     */
    public static final String UNDERLINE = "_";

    /**
     * 美元符号
     */
    public static final String DOLLAR_SEPARATOR = "$";

    /**
     * 并且符号
     */
    public static final String AND_SEPARATOR = "&";

    /**
     * 等于符号
     */
    public static final String EQUAL_SEPARATOR = "=";

    /**
     * utf-8编码
     */
    public static final String UTF_8_ENC = "UTF-8";

    /**
     * 应用默认组
     */
    public static final String APP_DEFAULT_GROUP = "*";

    /**
     * 所有应用部署ops组
     */
    public static final String ALL_APP_DEPLOY_OPS_GROUP = "*";

}
