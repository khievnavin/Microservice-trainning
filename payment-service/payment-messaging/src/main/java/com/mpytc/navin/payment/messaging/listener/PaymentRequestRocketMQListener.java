package com.mpytc.navin.payment.messaging.listener;

import com.mpytc.navin.payment.domain.dto.CreatePaymentCommand;
import com.mpytc.navin.payment.domain.port.input.message.PaymentRequestMessageListener;
import com.mpytc.navin.payment.messaging.mapper.PaymentMessagingMapper;
import com.mpytc.navin.rocketmq.consumer.RocketMQConsumer;
import com.mpytc.navin.rocketmq.model.PaymentRequestModel;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Consumes payment requests published by order-service on topic "ecommerce_order"
 * and runs the payment use case (debit / refund the customer's credit).
 */
@RocketMQMessageListener(
        topic = "ecommerce_order",
        consumerGroup = "${spring.application.name}-order-consumer-group"
)
@Component
@Slf4j
public class PaymentRequestRocketMQListener extends RocketMQConsumer<PaymentRequestModel> {

    private final PaymentRequestMessageListener paymentRequestMessageListener;
    private final PaymentMessagingMapper paymentMessagingMapper;

    protected PaymentRequestRocketMQListener(JsonMapper jsonMapper,
                                             PaymentRequestMessageListener paymentRequestMessageListener,
                                             PaymentMessagingMapper paymentMessagingMapper) {
        super(jsonMapper);
        this.paymentRequestMessageListener = paymentRequestMessageListener;
        this.paymentMessagingMapper = paymentMessagingMapper;
    }

    @Override
    protected void handle(Message<PaymentRequestModel> message) {
        PaymentRequestModel paymentRequestModel = message.getPayload();
        log.info("Payment request received: {}", paymentRequestModel);

        CreatePaymentCommand command = paymentMessagingMapper.toCreatePaymentCommand(paymentRequestModel);
        switch (paymentRequestModel.paymentOrderStatus()) {
            case PENDING -> paymentRequestMessageListener.completePayment(command);
            case CANCELLED -> paymentRequestMessageListener.cancelPayment(command);
        }
    }
}
