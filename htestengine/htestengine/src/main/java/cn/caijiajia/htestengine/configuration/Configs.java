package cn.caijiajia.htestengine.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.htestengine.common.vo.*;
import lombok.Getter;

import java.util.List;
import java.util.Map;

@AppConf
@Getter
public class Configs {

    /** 执行python脚本的方式 */
    @ConfElement(name = "execute_python_mode")
    private String pythonMode = "jython";

    /** 执行python脚本的方式 */
    @ConfElement(name = "test_python_script")
    private String testPythonScript;

    /**
     * playwright执行配置
     */
    @ConfElement(name = "htestengine_playwright_config")
    private TmplRunConfigVo playwrightConfig;


    /**
     * playwright执行配置
     */
    @ConfElement(name = "htestengine_selenium_config")
    private TmplRunConfigVo seleniumConfig;

    @ConfElement(name = "htestagent_script_run_config")
    private AgentRunVo agentRunVo;

    /**
     * agent监控心跳接口配置
     */
    @ConfElement(name = "htestagent_monitor_heartbeat_config")
    private AgentRunVo agentMonitorHeartbeatConfig;

    /**
     * agent心跳异常发送钉钉的接收人列表配置
     */
    @ConfElement(name = "htestagent_ding_talk_owner_config")
    private List<String> dingTalkOwnerConfig;

    /**
     * Agent 配置
     */
    @ConfElement(name = "htestagent_agent_config")
    private AgentConfigVO agentConfigVO;

    /**
     * HtestDemo 覆盖率接口和参数配置
     */
    @ConfElement(name = "htestdemo_coverage_config")
    private Map<String,Object> coverageConfigMap;

//    /**
//     * HtestDemo 覆盖率接口配置
//     */
//    @ConfElement(name = "htestdemo_coverage_api_config")
//    private Map<String, HtestdemoConfigVO> coverageApiConfigMap;
//
//    /**
//     * HtestDemo 覆盖率接口参数配置
//     */
//    @ConfElement(name = "htestdemo_coverage_param_config")
//    private GenerateCoverageParam generateCoverageParam;

    /**
     * 1，走新的逻辑，解析函数子模块
     * Agent 配置
     */
    @ConfElement(name = "func_parse_config")
    private Integer funcParseSwitch=1;


}
