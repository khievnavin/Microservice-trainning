package com.mpytc.navin.payment.messaging.listener;

import com.mpytc.navin.payment.domain.port.input.message.PaymentRequestMessageListener;
import com.mpytc.navin.payment.messaging.mapper.PaymentMessagingMapper;
import com.mpytc.navin.rocketmq.consumer.RocketMQConsumer;
import com.mpytc.navin.rocketmq.model.PaymentOrderStatus;
import com.mpytc.navin.rocketmq.model.PaymentRequestModel;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;


@Slf4j
@Component
@RocketMQMessageListener(
        topic = "ecommerce_order",            // order-service publishes OrderCreatedEvent here
        selectorExpression = "created",       // tag set by OrderCreateRocketMQPublisher
        consumerGroup = "${spring.application.name}-order-consumer-group")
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
        if (paymentRequestModel.paymentOrderStatus() == PaymentOrderStatus.PENDING) {
            log.info("Start completePayment with orderId: {}", paymentRequestModel.orderId());
            // TODO: start completePayment
            paymentRequestMessageListener.completePayment(
                    paymentMessagingMapper.toCreatePaymentCommand(paymentRequestModel)
            );
        } else if (paymentRequestModel.paymentOrderStatus() == PaymentOrderStatus.CANCELLED) {
            log.info("Start cancelPayment with orderId: {}", paymentRequestModel.orderId());
            // TODO: start cancelPayment
            paymentRequestMessageListener.cancelPayment(
                    paymentMessagingMapper.toCreatePaymentCommand(paymentRequestModel)
            );
        }
    }
}

//@Slf4j
//@Component
//@RocketMQMessageListener(
//        topic = "ecommerce_order",            // order-service publishes OrderCreatedEvent here
//        selectorExpression = "created",       // tag set by OrderCreateRocketMQPublisher
//        consumerGroup = "${spring.application.name}-order-consumer-group")
//public class PaymentRequestRocketMQListener extends RocketMQConsumer<PaymentRequestModel> {
//
//    private final CreatePaymentUseCase createPaymentUseCase;
//
//    protected PaymentRequestRocketMQListener(JsonMapper jsonMapper, CreatePaymentUseCase createPaymentUseCase) {
//        super(jsonMapper);
//        this.createPaymentUseCase = createPaymentUseCase;
//    }
//
//    @Override
//    protected void handle(Message<PaymentRequestModel> message) {
//        PaymentRequestModel request = message.getPayload();
//        log.info("Received payment request: {}", request);
//
//        switch (request.paymentOrderStatus()) {
//            case PENDING -> completePayment(request);
//            case CANCELLED -> {
//                // TODO: cancel/refund flow — needs PaymentRepository.findByOrderId + credit refund use case
//                log.warn("Cancel payment not implemented yet, orderId: {}", request.orderId());
//            }
//        }
//    }
//
//    private void completePayment(PaymentRequestModel request) {
//        log.info("Start completePayment with orderId: {}", request.orderId());
//        CreatePaymentCommand command = new CreatePaymentCommand(
//                UUID.fromString(request.orderId()),
//                UUID.fromString(request.customerId()),
//                request.price());
//        try {
//            CreatePaymentResult result = createPaymentUseCase.execute(command);
//            log.info("Payment {} {} for orderId: {}", result.paymentId(), result.paymentStatus(), request.orderId());
//        } catch (PaymentDomainException e) {
//            // Business rule failure (e.g. no credit / insufficient credit): retrying won't help,
//            // so don't rethrow — otherwise RocketMQ redelivers up to 16 times then sends to DLQ.
//            log.error("Payment failed for orderId: {} - {}", request.orderId(), e.getMessage());
//        }
//        // Any other exception (DB down, etc.) propagates → RocketMQ retries.
//    }
//}
