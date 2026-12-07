package com.mpytc.navin.payment.domain.dto;

import com.mpytc.navin.order.domain.valueobject.PaymentOrderStatus;
import java.math.BigDecimal;
import java.util.UUID;

public record CreatePaymentCommand(
        UUID paymentId,
        UUID orderId,
        UUID customerId,
        BigDecimal price,
        PaymentOrderStatus paymentOrderStatus
) {
}
