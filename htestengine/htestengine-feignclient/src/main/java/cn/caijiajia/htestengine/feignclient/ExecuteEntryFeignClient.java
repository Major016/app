package cn.caijiajia.htestengine.feignclient;

import cn.caijiajia.htestengine.common.ServiceConstant;
import cn.caijiajia.htestengine.common.req.DebugScriptReq;
import cn.caijiajia.htestengine.common.vo.PythonReturnValue;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author chenxiao
 * @date 2024/3/6
 */
@FeignClient(value= ServiceConstant.SERVICE_NAME,path=ServiceConstant.ROOT_URL)
public interface ExecuteEntryFeignClient {

    /** 调试python脚本 */
    @PostMapping("/debug/script")
    PythonReturnValue debugPythonScript(@RequestBody DebugScriptReq debugScriptReq);
}
