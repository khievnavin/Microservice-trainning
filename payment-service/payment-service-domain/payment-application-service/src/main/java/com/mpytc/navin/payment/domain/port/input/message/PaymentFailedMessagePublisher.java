package com.mpytc.navin.payment.domain.port.input.message;

import com.mpytc.navin.order.domain.event.publisher.DomainEventPublisher;
import com.mpytc.navin.payment.domain.event.PaymentFailedEvent;

public interface PaymentFailedMessagePublisher extends DomainEventPublisher<PaymentFailedEvent> {
}
