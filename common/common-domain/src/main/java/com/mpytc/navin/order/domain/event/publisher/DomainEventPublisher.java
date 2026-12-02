package com.mpytc.navin.order.domain.event.publisher;

import com.mpytc.navin.order.domain.event.DomainEvent;

public interface DomainEventPublisher<T extends DomainEvent> {
    void publish(T domainEvent);
}
