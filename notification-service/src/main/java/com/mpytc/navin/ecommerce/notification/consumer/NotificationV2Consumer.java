package com.mpytc.navin.ecommerce.notification.consumer;


import com.mpytc.navin.rocketmq.consumer.RocketMQConsumer;
import com.mpytc.navin.rocketmq.model.PaymentRequestModel;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = "ecommerce_order",
        consumerGroup = "${spring.application.name}-order-consumer-group")

public class NotificationV2Consumer extends RocketMQConsumer<PaymentRequestModel> {

    protected NotificationV2Consumer(JsonMapper jsonMapper) {
        super(jsonMapper);
    }

    @Override
    protected void handle(Message<PaymentRequestModel> message) {
        log.info("Received order message: orderId={}, customerId={}",
                message.getPayload().orderId(),
                message.getPayload().customerId());
    }
}
