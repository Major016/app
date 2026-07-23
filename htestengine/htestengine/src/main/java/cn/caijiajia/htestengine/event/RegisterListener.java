package cn.caijiajia.htestengine.event;

import cn.caijiajia.htestauto.dto.contant.RedisKeyConstant;
import cn.caijiajia.htestengine.comp.RedisUtils;
import cn.caijiajia.htestengine.utils.NetworkUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
@Component
@Slf4j
public class RegisterListener implements ApplicationListener<ApplicationReadyEvent> {

    private static final String LOCAL_HOST = "127.0.0.1";

    @Resource
    private RedisUtils redisUtils;

    @Value("${app.env}")
    private String appEnv;

    /** engine启动，注册到redis */
    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        String localIp = NetworkUtils.getLocalIp();
        log.info("engine start register localIp={}", localIp);
        if ("local".equals(appEnv) || "pre".equals(appEnv) || LOCAL_HOST.equals(localIp)) {
            return;
        }
        if (localIp != null) {
            log.info("engine启动注册,ip:{}", localIp);
            redisUtils.setMapValue(RedisKeyConstant.ENGINE_REGISTER_KEY, localIp, "0");
            redisUtils.setMapValue(RedisKeyConstant.ENGINE_WEB_REGISTER_KEY, localIp, "0");
        }
    }
}
