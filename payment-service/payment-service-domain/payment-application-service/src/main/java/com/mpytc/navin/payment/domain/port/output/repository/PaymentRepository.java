package com.mpytc.navin.payment.domain.port.output.repository;

import com.mpytc.navin.order.domain.valueobject.OrderId;
import com.mpytc.navin.payment.domain.entity.Payment;

import java.util.Optional;

public interface PaymentRepository {
    Optional<Payment> findByOrderId(OrderId orderId);

    Payment save(Payment payment);
}
