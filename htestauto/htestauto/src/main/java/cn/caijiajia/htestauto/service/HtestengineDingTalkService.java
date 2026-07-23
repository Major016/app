package cn.caijiajia.htestauto.service;

import cn.caijiajia.htestauto.common.resp.EmployeeResp;
import cn.caijiajia.htestauto.common.vo.TestAgentVO;
import cn.caijiajia.htestauto.dto.enums.DingTalkMsgTemplateEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/1/9 17:31
 **/

@Service
@Slf4j
public class HtestengineDingTalkService {

    @Resource
    private DingTalkService dingTalkService;
    @Resource
    private InnerSsoCacheService innerSsoCacheService;

    /**
     * 发送钉钉通知：检测agent异常，发送钉钉通知
     * 执行机IP地址:http://172.19.10.3
     * 执行机port: 5000
     * @param
     */
    public void sendAgentHeartbeatExceptionDingInfo(TestAgentVO testAgent, List<String> owners) {
        Map<String, Object> params = new HashMap<>();
        params.put("noticeName", "执行Agent心跳检测异常通知");
        params.put("ipAddress", testAgent.getIpAddress());
        params.put("ipPort", testAgent.getIpPort());
        //params.put("method",entity.getMethod());

        Map<String, Object> sengGroupMarkdownMessage = new HashMap<>(params);

        if(CollectionUtils.isEmpty(owners)){
            return;
        }
        for(String owner : owners){
            EmployeeResp employeeResp = innerSsoCacheService.getByCommonName(owner);
            dingTalkService.sendMessageByRobot(DingTalkMsgTemplateEnum.AGENT_HEARTBEAT_EXCEPTION_INFO.getKey(),
                    employeeResp.getUserId(), sengGroupMarkdownMessage);
        }
    }
}
