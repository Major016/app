package cn.caijiajia.htestauto.consumer;

import cn.caijiajia.htestauto.configuration.Configs;
import cn.caijiajia.htestauto.dto.api.change.ApiDiffReportDetailDto;
import cn.caijiajia.htestauto.service.ApiChangeNoticeService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/10/28 10:35
 **/

@Component
@Slf4j
public class ApicenterTestConsumer {

    @Resource
    private ApiChangeNoticeService apiChangeNoticeService;

    @Resource
    private Configs configs;

    /**
     *
     * @param message 接收到的消息字符串，预期是一个ApiDiffReportDetailDto对象
     */
    public void onMessage(@Payload String message) {

        log.info("ApicenterTestConsumer->message={}", message);

        try{

            if(configs.getDesignConsumerHandle()==1){
                apiChangeNoticeService.handle(message);
                return;
            }
            log.info("未开启【提测阶段】消息处理开关");

        }catch (Exception e){
            log.error("提测阶段发布消息处理出错了,{}", e);
        }

    }
}
