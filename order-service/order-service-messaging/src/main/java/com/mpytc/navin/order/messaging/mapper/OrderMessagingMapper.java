package com.mpytc.navin.order.messaging.mapper;

import com.mpytc.navin.order.domain.dto.CancelOrderPaymentCommand;
import com.mpytc.navin.order.domain.dto.CompleteOrderPaymentCommand;
import com.mpytc.navin.rocketmq.model.PaymentResponseModel;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMessagingMapper {

    CompleteOrderPaymentCommand paymentResponseModelToCompleteOrderPaymentCommand(
            PaymentResponseModel paymentResponseModel
    );

    CancelOrderPaymentCommand paymentResponseModelToCancelOrderPaymentCommand(
            PaymentResponseModel paymentResponseModel
    );
}
