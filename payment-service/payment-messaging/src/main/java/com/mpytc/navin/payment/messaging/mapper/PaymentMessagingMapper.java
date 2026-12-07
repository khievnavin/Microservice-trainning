package com.mpytc.navin.payment.messaging.mapper;


import com.mpytc.navin.payment.domain.dto.CreatePaymentCommand;
import com.mpytc.navin.rocketmq.model.PaymentRequestModel;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaymentMessagingMapper {

    CreatePaymentCommand toCreatePaymentCommand(PaymentRequestModel paymentRequestModel);

}