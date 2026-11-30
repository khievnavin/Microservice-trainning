package com.mpytc.navin.ecommerce.notification.consumer;


import com.mpytc.navin.ecommerce.notification.dto.NotificationDto;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = "ecommerce_notification",
        consumerGroup = "${spring.application.name}-consumer-group")

public class NotificationConsumer implements RocketMQListener<NotificationDto> {

    @Override
    public void onMessage(NotificationDto message){
        log.info("Received message: {}= {}",
                message.getKey(),
                message.getMessage());
    }
}
