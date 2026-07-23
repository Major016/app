package cn.caijiajia.htestauto.feignclient;

import cn.caijiajia.htestauto.common.ServiceConstant;
import cn.caijiajia.htestauto.common.req.AgentHeartbeatExceptionInfo;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/1/9 18:34
 **/
@FeignClient(value= ServiceConstant.SERVICE_NAME,path=ServiceConstant.ROOT_URL)
public interface SendDingTalkFeignClient {

    @PostMapping("/send/dingTalk/info")
    CommonResp<String> sendDingTalkMsg(@RequestBody AgentHeartbeatExceptionInfo req);


}
