package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.AgentHeartbeatExceptionInfo;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.service.HtestengineDingTalkService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import io.swagger.annotations.Api;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/1/13 10:24
 **/
@RestController
@Api(value = "发送钉钉通知")
public class SendDingTalkController {

    @Resource
    private HtestengineDingTalkService htestengineDingTalkService;

    @PostMapping("/send/dingTalk/info")
    public CommonResp<String> sendDingTalk(@RequestBody AgentHeartbeatExceptionInfo req){
        if(req == null||req.getTestAgent()==null|| CollectionUtils.isEmpty(req.getOwners())){
            return CommonRespUtils.success();
        }
        htestengineDingTalkService.sendAgentHeartbeatExceptionDingInfo(req.getTestAgent(),req.getOwners());
        return CommonRespUtils.success(null);
    }
}