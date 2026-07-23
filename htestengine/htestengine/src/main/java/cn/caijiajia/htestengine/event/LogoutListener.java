package cn.caijiajia.htestengine.event;

import cn.caijiajia.htestauto.dto.contant.RedisKeyConstant;
import cn.caijiajia.htestengine.comp.RedisUtils;
import cn.caijiajia.htestengine.utils.NetworkUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
@Component
@Slf4j
public class LogoutListener implements ApplicationListener<ContextClosedEvent> {

    @Resource
    private RedisUtils redisUtils;

    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        String localIp = NetworkUtils.getLocalIp();
        log.info("注销engine,ip:{}", localIp);
        if (localIp != null) {
            redisUtils.deleteMapValue(RedisKeyConstant.ENGINE_REGISTER_KEY, localIp);
            redisUtils.deleteMapValue(RedisKeyConstant.ENGINE_WEB_REGISTER_KEY, localIp);
        }
    }

//    @Override
//    public void destroy() throws Exception {
//        String localIp = NetworkUtils.getLocalIp();
//        log.info("尝试注销engine,ip:{}", localIp);
//        if (localIp != null) {
//            log.info("engine注销,ip:{}", localIp);
//            redisUtils.deleteMapValue(RedisKeyConstant.ENGINE_REGISTER_KEY, localIp);
//        }
//    }
}
