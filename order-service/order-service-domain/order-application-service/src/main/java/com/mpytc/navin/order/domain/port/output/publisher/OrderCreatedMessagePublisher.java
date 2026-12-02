package com.mpytc.navin.order.domain.port.output.publisher;

import com.mpytc.navin.order.domain.event.OrderCreatedEvent;
import com.mpytc.navin.order.domain.event.publisher.DomainEventPublisher;

public interface OrderCreatedMessagePublisher
    extends DomainEventPublisher<OrderCreatedEvent> {
    void publish(OrderCreatedEvent domainEvent);
}
