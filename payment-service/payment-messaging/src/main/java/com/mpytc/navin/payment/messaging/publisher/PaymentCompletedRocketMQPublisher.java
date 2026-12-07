package com.mpytc.navin.payment.messaging.publisher;

import com.mpytc.navin.payment.domain.port.input.message.PaymentCompletedMessagePublisher;
import com.mpytc.navin.payment.domain.event.PaymentCompletedEvent;
import com.mpytc.navin.payment.messaging.mapper.PaymentMessagingMapper;
import com.mpytc.navin.rocketmq.model.PaymentResponseModel;
import com.mpytc.navin.rocketmq.producer.RocketMQProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageConst;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentCompletedRocketMQPublisher implements PaymentCompletedMessagePublisher {

    private final PaymentMessagingMapper paymentMessagingMapper;
    private final RocketMQProducer rocketMQProducer;

    @Override
    public void publish(PaymentCompletedEvent domainEvent) {
        PaymentResponseModel paymentResponseModel = paymentMessagingMapper.toPaymentResponseModel(domainEvent);
        log.info("Publishing payment completed event for order ID: {}", paymentResponseModel);
        Message<PaymentResponseModel> msgPayload = MessageBuilder.withPayload(paymentResponseModel)
                .setHeader(MessageConst.PROPERTY_TAGS, "completed")
                .setHeader(MessageConst.PROPERTY_KEYS, paymentResponseModel.paymentId())
                .build();
        rocketMQProducer.send("ecommerce_payment", "completed", msgPayload);
    }
}
