package cn.caijiajia.htestauto.delegator;

import cn.caijiajia.registryplus.common.bo.AppDto;
import com.github.pagehelper.PageInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import static cn.caijiajia.htestauto.delegator.RegistryAppFeignClient.ROOT_URL_REGISTRY;
import static cn.caijiajia.htestauto.delegator.RegistryAppFeignClient.SERVICE_NAME;

/**
 * @author chenxiao
 * @date 2024/3/15
 */
@FeignClient(value = SERVICE_NAME, path = ROOT_URL_REGISTRY)
public interface RegistryAppFeignClient {
    String SERVICE_NAME = "registryplus";

    String ROOT_URL_REGISTRY = "/" + SERVICE_NAME;

    @GetMapping("/apps:page")
    PageInfo<AppDto> getAppList(@RequestParam(name = "context", required = false, defaultValue = "") String context,
                                @RequestParam(name = "appType", required = false, defaultValue = "") String appType,
                                @RequestParam(name = "appLevel", required = false, defaultValue = "") String appLevel,
                                @RequestParam(name = "appStatus", required = false, defaultValue = "") String appStatus,
                                @RequestParam(name = "page", required = false, defaultValue = "1") Integer page,
                                @RequestParam(name = "perPage", required = false, defaultValue = "10") Integer perPage);
}
