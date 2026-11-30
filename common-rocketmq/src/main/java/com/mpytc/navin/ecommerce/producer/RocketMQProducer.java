package com.mpytc.navin.ecommerce.producer;

import org.springframework.messaging.Message;

public interface RocketMQProducer {
    void send(String topic,  Message<?> message);
}
