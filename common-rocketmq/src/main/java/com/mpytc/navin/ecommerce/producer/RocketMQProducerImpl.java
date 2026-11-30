package com.mpytc.navin.ecommerce.producer;

import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.Message;

public class RocketMQProducerImpl implements RocketMQProducer{

    //private final RocketMQTemplate rocketMQTemplate;

    @Override
    public void send(String topic, Message<?> message) {

    }
}
