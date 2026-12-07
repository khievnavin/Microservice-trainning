package com.mpytc.navin.payment.persistence.mapper;

import com.mpytc.navin.payment.domain.entity.Payment;
import com.mpytc.navin.payment.persistence.entity.PaymentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentPersistenceMapper {
    @Mapping(source = "id.value", target = "id")
    @Mapping(source = "customerId.value", target = "customerId")
    @Mapping(source = "orderId.value", target = "orderId")
    @Mapping(source = "price.amount", target = "price")
    PaymentEntity paymentToPaymentEntity(Payment payment);

    @Mapping(target = "paymentId.value", source = "id")
    @Mapping(target = "customerId.value", source = "customerId")
    @Mapping(target = "orderId.value", source = "orderId")
    @Mapping(target = "price.amount", source = "price")
    Payment paymentEntityToPayment(PaymentEntity paymentEntity);
}
