package cn.caijiajia.htestengine.service;

import cn.caijiajia.apicenter.common.dto.ApiDocInfo;
import cn.caijiajia.apicenter.feignclient.ApiCenterFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author chenxiao
 * @date 2024/3/4
 */
@Service
public class ApiCenterService {

    @Autowired
    private ApiCenterFeignClient apiFeignClient;


    /** 根据apiId和apiVersion查询详情 */
    public ApiDocInfo getApiDetail(String apiId, String apiVersion) {
        return apiFeignClient.getApiInfo(apiId, apiVersion);
    }

}
