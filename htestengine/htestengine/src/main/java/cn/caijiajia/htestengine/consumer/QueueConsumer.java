package cn.caijiajia.htestengine.consumer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class QueueConsumer {

    public void receive(@Payload Object message) {
        log.info("Received msg: {}", message);

        // business logic code here
    }
}
