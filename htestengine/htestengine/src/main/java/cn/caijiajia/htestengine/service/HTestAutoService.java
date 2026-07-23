package cn.caijiajia.htestengine.service;

import cn.caijiajia.htestauto.common.req.AgentHeartbeatExceptionInfo;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.web.TestEntityContentVO;
import cn.caijiajia.htestauto.dto.CaseDataVO;
import cn.caijiajia.htestauto.feignclient.CaseApiDataFeignClient;
import cn.caijiajia.htestauto.feignclient.SendDingTalkFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/16
 */
@Component
public class HTestAutoService {

    @Autowired
    private CaseApiDataFeignClient caseApiDataFeignClient;

    @Autowired
    private SendDingTalkFeignClient sendingTalkFeignClient;

    /** 查询用例的请求参数。包含入口中参数化的 */
    public List<CaseDataVO> getApiReqParams(Long caseId, String env) {
        CommonResp<List<CaseDataVO>> commonResp = caseApiDataFeignClient.getCaseData(caseId, env);
        return commonResp.getData();
    }

    /** 查询用例的模板参数 */
    public TestEntityContentVO getTmplParams(Long caseId, String env) {
        CommonResp<TestEntityContentVO> commonResp = caseApiDataFeignClient.getWebCaseData(caseId, env, 0);
        return commonResp.getData();
    }

    public TestEntityContentVO getEntityContent(Long var1) {
        CommonResp<TestEntityContentVO> commonResp = caseApiDataFeignClient.getEntityContent(var1);
        return commonResp.getData();
    }

    public String sendAgentExceptionDingTalk(AgentHeartbeatExceptionInfo req) {
        CommonResp<String> commonResp = sendingTalkFeignClient.sendDingTalkMsg(req);
        return commonResp.getData();
    }
}
