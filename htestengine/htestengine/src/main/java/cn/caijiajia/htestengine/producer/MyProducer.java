package cn.caijiajia.htestengine.producer;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class MyProducer {

    @Autowired
    private CjjRabbitTemplate rabbitTemplate;


    /**
     * queue/exchange/listener 配置在 resources/applicationContext.xml中
     * <p>
     * <p>
     * here we send message and you will receive message in class QueueConsumer.java
     *
     * @param uid
     * @param loginTime
     */
    public void sendLoginMessage(String uid, long loginTime) {

        Map<String, Object> msg = new HashMap<>();
        msg.put(uid, uid);
        msg.put("loginTime", loginTime);
        rabbitTemplate.convertAndSend(Exchange.SPRING_BOOT_EXCHANGE, null, msg);

    }
}
