package com.mpytc.navin.payment.domain.port.input.message;

import com.mpytc.navin.order.domain.event.publisher.DomainEventPublisher;
import com.mpytc.navin.payment.domain.event.PaymentCancelledEvent;

public interface PaymentCancelledMessagePublisher extends DomainEventPublisher<PaymentCancelledEvent> {
}
