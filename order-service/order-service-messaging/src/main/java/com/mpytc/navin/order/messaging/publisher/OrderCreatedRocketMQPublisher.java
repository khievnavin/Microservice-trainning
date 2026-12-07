package com.mpytc.navin.order.messaging.publisher;

import com.mpytc.navin.order.domain.event.OrderCreatedEvent;
import com.mpytc.navin.order.domain.port.output.publisher.OrderCreatedMessagePublisher;
import com.mpytc.navin.rocketmq.model.PaymentOrderStatus;
import com.mpytc.navin.rocketmq.model.PaymentRequestModel;
import com.mpytc.navin.rocketmq.producer.RocketMQProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageConst;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCreatedRocketMQPublisher implements OrderCreatedMessagePublisher {

    private final RocketMQProducer rocketMQProducer;

    @Override
    public void publish(OrderCreatedEvent domainEvent) {
        String orderId = domainEvent.getOrder().getId().value().toString();
        log.info("Order created event published: {}", orderId);

        // Map domain event (OrderCreatedEvent) to contract model (PaymentRequestModel)
        PaymentRequestModel paymentRequestModel = PaymentRequestModel.builder()
                .orderId(orderId)
                .customerId(domainEvent.getOrder().getCustomerId().value().toString())
                .price(domainEvent.getOrder().getPrice().getAmount())
                .paymentOrderStatus(PaymentOrderStatus.PENDING)
                .build();

        Message<PaymentRequestModel> message = MessageBuilder.withPayload(paymentRequestModel)
                .setHeader(MessageConst.PROPERTY_TAGS, "created")
                .setHeader(MessageConst.PROPERTY_KEYS, orderId)
                .build();

        rocketMQProducer.send("ecommerce_order", "created", message);
    }
}
