package cn.caijiajia.htestcoverage.acl.bettercds.impl;

import cn.caijiajia.bettercds.common.resp.PipelineHistoryResp;
import cn.caijiajia.bettercds.common.resp.PodResp;
import cn.caijiajia.bettercds.common.resp.ProductResp;
import cn.caijiajia.htestcoverage.bo.PodBo;
import cn.caijiajia.htestcoverage.bo.PodInfoBo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(value = "bettercds", path = "/bettercds")
public interface BettercdsFeign {
    @RequestMapping(value = "/pipeline-histories", method = RequestMethod.GET)
    List<PipelineHistoryResp> getPipelineHistory(@RequestParam(name = "appName") String appName,
                                                 @RequestParam(name = "env", required = false) String env,
                                                 @RequestParam(name = "code", required = false) String code);


    @RequestMapping(value = "/getPodInfo", method = RequestMethod.GET)
    List<PodInfoBo> getPodInfo(@RequestParam(name = "appName") String appName,
                               @RequestParam(name = "env") String env);


    /**
     * 查询部署的pod信息
     *
     * @param cluster 集群 e.g：ali_bj_sit_03
     * @param service openShift service名，应用名，e.g：tdcore
     * @param group   e.g：a
     * @return
     */
    @GetMapping("/deployment/{cluster}/{service}/{group}/pods")
    List<PodResp> getDeploymentPodInfo(@PathVariable("cluster") String cluster,
                                       @PathVariable("service") String service,
                                       @PathVariable("group") String group);

    /**
     * 使用这个接口来获取pod的ip信息等内容
     *
     * @param cluster 集群e.g：ali_bj_sit_03
     * @param appName 应用名： e.g：tdcore
     * @param podName pod名称：e.g：tdcore-a-8db5f585b-l7jsn
     * @return
     */
    @GetMapping("/ack/{cluster}/{appName}/{podName}/pod")
    PodBo getPod(@PathVariable(value = "cluster") String cluster,
                 @PathVariable(value = "appName") String appName,
                 @PathVariable(value = "podName") String podName);

    @RequestMapping(value = "/products/{env}/deployed", method = RequestMethod.GET)
    List<ProductResp> getAppDeployedProduct(@PathVariable(value = "env") String env,
                                            @RequestParam(value = "appNames") String appNames);

}
