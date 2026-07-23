package cn.caijiajia.htestengine.common.vo;


import lombok.Data;

@Data
public class AgentConfigVO {

    /**
     * agentId
     */
    private String agentId = "2f4825e378c848eeac90285943ebbe96";

    /**
     * 每次自动生成用例数量
     */
    private Integer generateCaseNum = 2;

    /**
     * 每次指定几个参数进行变异
     */
    private Integer generateParamNum = 1;

    /**
     * 覆盖率不达标后继续生成用例最大次数
     */
    private Integer agentLoopMaxNum = 5;

    /**
     * 0:指定参数 1:随机参数生成用例
     */
    private Integer generateMode = 0;

    /**
     * AI代理地址
     */
    private String aiAgentUrl = "/aiassistant/langserve/agent-release/%s/invoke";

    private double coverageThreshold = 20.0;
}
