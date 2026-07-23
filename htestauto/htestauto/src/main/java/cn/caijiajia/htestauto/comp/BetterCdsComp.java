package cn.caijiajia.htestauto.comp;

import cn.caijiajia.htestauto.appdto.BcdsAppPodDetailDTO;
import cn.caijiajia.htestauto.configuration.Configs;
import cn.caijiajia.htestauto.utils.HttpClientUtils;
import com.alibaba.fastjson.JSONArray;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/10/15 14:54
 */

@Component
@Slf4j
public class BetterCdsComp {

    @Value("${bettercds.host}")
    private String betterCdsHost;

    @Autowired
    private Configs configs;

    public List<BcdsAppPodDetailDTO> getAppRunningPodList(String appName) {
        String path = configs.getBcdsGetAppPodRunningDetailUrlPath();
        String replacePath = "";
        if (path.contains("${appName}")) {
            replacePath = path.replace("${appName}", appName);
        } else {
            log.error("get_app_pod_running_detail_url_path配置错误，没有配置${appName}占位符，请检查配置");
            return Collections.emptyList();
        }
        String resp = HttpClientUtils.doGet(betterCdsHost + replacePath, new HashMap<>(1), null);
        log.info("获取bcds当前环境制品详情,appName={}, replacePath: {},resp: {}", appName, replacePath, resp);
        JSONArray respJsonArray = JSONArray.parseArray(resp);
        List<BcdsAppPodDetailDTO> pageResponse = respJsonArray.toJavaList(BcdsAppPodDetailDTO.class);
        if (pageResponse == null || CollectionUtils.isEmpty(pageResponse)) {
            return Collections.emptyList();
        }
        // 过滤掉微服务环境,并且按id从大到小排序
        return pageResponse.stream().filter(bcdsAppPodDetailDTO -> StringUtils.isEmpty(bcdsAppPodDetailDTO.getMicroEnv())).sorted((o1, o2) -> o2.getId().compareTo(o1.getId())).collect(Collectors.toList());
    }

}
