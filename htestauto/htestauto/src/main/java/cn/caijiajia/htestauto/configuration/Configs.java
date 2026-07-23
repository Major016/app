package cn.caijiajia.htestauto.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.htestauto.common.vo.DingTalkRobotConfigVo;
import cn.caijiajia.htestauto.common.vo.NoticeMsgTemplateVo;
import cn.caijiajia.htestauto.domain.ConfVariable;
import cn.caijiajia.htestauto.dto.AgentConfigVO;
import com.google.common.collect.Maps;
import lombok.Getter;

import java.util.List;
import java.util.Map;

@AppConf
@Getter
public class Configs {

    /** engine执行用例的最大并发数 */
    @ConfElement(name = "engine_max_task_num")
    private Integer engineMaxTaskNum = 50;

    @ConfElement(name = "engine_web_max_task_num")
    private Integer engineWebMaxTaskNum = 10;

    /** oss bucketName */
    @ConfElement(name = "oss_bucket_name")
    private String bucketName;

    /** oss bucketName */
    @ConfElement(name = "test_api_status")
    private String apiStatus;

    /**
     * 钉钉机器人配置
     */
    @ConfElement(name = "htestauto_ding_talk_robot_info")
    private DingTalkRobotConfigVo dingTalkRobotConfig;

    /**
     * 钉钉模板配置
     */
    @ConfElement(name = "htestauto_robot_notice_template")
    @Getter
    private Map<String, List<NoticeMsgTemplateVo>> dingTalkNoticeTemplate = Maps.newHashMap();

    /** dingTalkIdTest */
    @ConfElement(name = "ding_talk_id_test")
    private String dingTalkTestId;

    /**
     * 用于区分/apis/{apiId}:diff【请求和响应多一层children】 和/apis/{apiId} 两个接口
     * 0-走/apis/{apiId} 接口，老接口
     * 1-走/apis/{apiId}:diff接口
     */
    @ConfElement(name = "api_definition_on")
    private Integer apiDefinitionSwitch=0;

    /**
     * 版本升级、维护消息处理开关
     * 0-关闭
     * 1-开启
     */
    @ConfElement(name = "design_consumer_handle")
    private Integer designConsumerHandle=0;

    /**
     * 版本发布消息处理开关
     * 0-关闭
     * 1-开启
     */
    @ConfElement(name = "publish_consumer_handle")
    private Integer publishConsumerHandle=0;

    @ConfElement(name = "get_app_pod_running_detail_url_path")
    private String bcdsGetAppPodRunningDetailUrlPath;

    @ConfElement(name = "shuhe_root_org_id")
    private String rootOrgId="fa8b7174-54ce-11e8-84a4-06a4fb692952";

    /**
     * 默认单位：天
     */
    @ConfElement(name = "automated_api_change_task_cycle")
    private Integer apiChangeTaskCycle=14;

    /**
     * 默认管理员开放权限
     */
    @ConfElement(name = "conf_function_administrator_config")
    private List<String> adminConfigs;


    @ConfElement(name = "htestauto_prod_open_api_urls")
    private String prodOpenApiUrl = "http://openapi.api.huanbeiapi.com";

    @ConfElement(name = "htestauto_prod_open_api_rc")
    private String prodOpenApiRC = "SHUHE_SIT";

    /**
     * Agent 配置
     */
    @ConfElement(name = "agent_config")
    private AgentConfigVO agentConfigVO;

    @ConfElement(name = "mock_conf_variable_config")
    private Map<String,String> mockConfVariableConfig1;

    @ConfElement(name = "mock_conf_variable_config")
    private List<ConfVariable> mockConfVariableConfig;

}
