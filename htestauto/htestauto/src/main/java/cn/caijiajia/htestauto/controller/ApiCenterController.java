package cn.caijiajia.htestauto.controller;

import cn.caijiajia.apicenter.common.dto.ApiDocInfo;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.service.ApiCenterService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author chenxiao
 * @date 2024/3/4
 */
@RestController
public class ApiCenterController {

    @Resource
    private ApiCenterService apiCenterService;

    @GetMapping("/api/detail")
    public CommonResp<ApiDocInfo> getApiDetail(@RequestParam String apiId, @RequestParam String apiVersion) {
        return CommonRespUtils.success(apiCenterService.getApiDetail(apiId, apiVersion));
    }

}