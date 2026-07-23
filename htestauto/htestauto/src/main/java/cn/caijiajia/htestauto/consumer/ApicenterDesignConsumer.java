package cn.caijiajia.htestauto.consumer;

import cn.caijiajia.htestauto.configuration.Configs;
import cn.caijiajia.htestauto.dto.api.change.ApiDesign;
import cn.caijiajia.htestauto.service.*;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/8 11:21
 **/

@Component
@Slf4j
public class ApicenterDesignConsumer {

    @Resource
    private ApiChangeNoticeService apiChangeNoticeService;

    @Resource
    private Configs configs;


    /**
     *
     * @param message 接收到的消息字符串，预期是一个ApiDesign对象
     */
    public void onMessage(@Payload String message) {

        log.info("ApicenterDesignConsumer->message={}", message);


        ApiDesign apiDesign = JSONObject.parseObject(message, ApiDesign.class);

        if(configs.getDesignConsumerHandle()==1){
            //apiChangeNoticeService.handle(message);
            return;
        }
        log.info("未开启版本升级、维护消息处理开关");

    }


}
