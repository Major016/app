package cn.caijiajia.htestauto.common.req;

import cn.caijiajia.htestauto.common.vo.TestAgentVO;
import lombok.Data;

import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/1/9 18:43
 **/
@Data
public class AgentHeartbeatExceptionInfo {

    private TestAgentVO testAgent;
    private List<String> owners;
}
