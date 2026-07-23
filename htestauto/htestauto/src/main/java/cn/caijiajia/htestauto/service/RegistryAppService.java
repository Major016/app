package cn.caijiajia.htestauto.service;

import cn.caijiajia.htestauto.delegator.RegistryAppFeignClient;
import cn.caijiajia.registryplus.common.bo.AppDto;
import com.github.pagehelper.PageInfo;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author chenxiao
 * @date 2024/3/15
 */
@Slf4j
@Service
public class RegistryAppService implements SmartInitializingSingleton {

    private static final String APP ="app";

    private final Cache<String, List<String>> allAppCache = CacheBuilder.newBuilder()
            .maximumSize(10)
            .expireAfterWrite(2, TimeUnit.HOURS)
            .build();

    @Autowired
    private RegistryAppFeignClient registryAppFeignClient;

    /** 从registry获取所有应用列表 */
    private List<String> queryAppList() {
        List<String> appList = new ArrayList<>();
        try {
            String appStatus = "NOT_READY,ONLINE";
            PageInfo<AppDto> result = registryAppFeignClient.getAppList(null, null, null, appStatus, 1, 5000);
            List<AppDto> appDtoList = result.getList();
            appDtoList.forEach(appDto -> appList.add(appDto.getContext()));
        }catch (Exception e){
            log.error("HTestAuto获取AppList错误", e);
            return appList;
        }
        return appList;
    }

    public List<String> getAllApp() {
        List<String> appList = allAppCache.getIfPresent(APP);
        if (CollectionUtils.isNotEmpty(appList)) {
            return appList;
        }
        List<String> allApp = queryAppList();
        allAppCache.put(APP, allApp);
        return allApp;
    }

    @Override
    public void afterSingletonsInstantiated() {
        List<String> allAppList = this.queryAppList();
        allAppCache.put(APP, allAppList);
    }
}
