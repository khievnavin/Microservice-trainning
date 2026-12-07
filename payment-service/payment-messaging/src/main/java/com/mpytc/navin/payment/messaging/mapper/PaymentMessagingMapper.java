package com.mpytc.navin.payment.messaging.mapper;


import com.mpytc.navin.payment.domain.dto.CreatePaymentCommand;
import com.mpytc.navin.payment.domain.event.PaymentCancelledEvent;
import com.mpytc.navin.payment.domain.event.PaymentCompletedEvent;
import com.mpytc.navin.payment.domain.event.PaymentFailedEvent;
import com.mpytc.navin.rocketmq.model.PaymentRequestModel;
import com.mpytc.navin.rocketmq.model.PaymentResponseModel;
import com.mpytc.navin.rocketmq.model.PaymentStatus;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaymentMessagingMapper {

    CreatePaymentCommand toCreatePaymentCommand(PaymentRequestModel paymentRequestModel);

    default PaymentResponseModel toPaymentResponseModel(PaymentCompletedEvent domainEvent) {
        return PaymentResponseModel.builder()
                .paymentId(domainEvent.getPayment().getId().value().toString())
                .orderId(domainEvent.getPayment().getOrderId().value().toString())
                .customerId(domainEvent.getPayment().getCustomerId().value().toString())
                .price(domainEvent.getPayment().getPrice().getAmount())
                .paymentStatus(PaymentStatus.valueOf(domainEvent.getPayment().getPaymentStatus().name()))
                .createdAt(domainEvent.getPayment().getCreatedAt().toInstant())
                .failureMessages(domainEvent.getFailureMessages())
                .build();
    }

    default PaymentResponseModel toPaymentResponseModel(PaymentCancelledEvent domainEvent) {
        return PaymentResponseModel.builder()
                .paymentId(domainEvent.getPayment().getId().value().toString())
                .orderId(domainEvent.getPayment().getOrderId().value().toString())
                .customerId(domainEvent.getPayment().getCustomerId().value().toString())
                .price(domainEvent.getPayment().getPrice().getAmount())
                .paymentStatus(PaymentStatus.valueOf(domainEvent.getPayment().getPaymentStatus().name()))
                .createdAt(domainEvent.getPayment().getCreatedAt().toInstant())
                .failureMessages(domainEvent.getFailureMessages())
                .build();
    }

    default PaymentResponseModel toPaymentResponseModel(PaymentFailedEvent domainEvent) {
        return PaymentResponseModel.builder()
                .paymentId(domainEvent.getPayment().getId().value().toString())
                .orderId(domainEvent.getPayment().getOrderId().value().toString())
                .customerId(domainEvent.getPayment().getCustomerId().value().toString())
                .price(domainEvent.getPayment().getPrice().getAmount())
                .paymentStatus(PaymentStatus.valueOf(domainEvent.getPayment().getPaymentStatus().name()))
                .createdAt(domainEvent.getPayment().getCreatedAt().toInstant())
                .failureMessages(domainEvent.getFailureMessages())
                .build();
    }

}