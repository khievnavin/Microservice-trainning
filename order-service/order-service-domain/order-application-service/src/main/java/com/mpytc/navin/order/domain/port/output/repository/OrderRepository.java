package com.mpytc.navin.order.domain.port.output.repository;

import com.mpytc.navin.order.domain.entity.Order;
import com.mpytc.navin.order.domain.valueobject.OrderId;

import java.util.Optional;

public interface OrderRepository {

    //secondary port

    Order saveOrder(Order order);
    Optional<Order> findById(OrderId orderId);

}
