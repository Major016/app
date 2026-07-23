package cn.caijiajia.htestconfig.consumer;

import cn.caijiajia.framework.global.GlobalConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class QueueConsumer2 implements MessageListener {


    @Override
    public void onMessage(Message message) {

        String messageBody = new String(message.getBody(), GlobalConstants.DEFAULT_CHARSET);

        MessageProperties messageProperties = message.getMessageProperties();

        // exchange info
        String receivedExchange = messageProperties.getReceivedExchange();

        log.info("consumer2 received message:{}, messageProperties:{}, receivedExchange:{}", messageBody, messageProperties,receivedExchange);
        // other business cod here
    }
}
