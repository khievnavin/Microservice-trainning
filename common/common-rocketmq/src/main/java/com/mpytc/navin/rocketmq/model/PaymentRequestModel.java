package com.mpytc.navin.rocketmq.model;

import lombok.Builder;

@Builder
public record PaymentRequestModel(
        String orderId,
        String customerId
) {
}
