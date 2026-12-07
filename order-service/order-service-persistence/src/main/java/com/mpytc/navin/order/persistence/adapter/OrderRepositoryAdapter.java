package com.mpytc.navin.order.persistence.adapter;

import com.mpytc.navin.order.domain.entity.Order;
import com.mpytc.navin.order.domain.port.output.repository.OrderRepository;
import com.mpytc.navin.order.domain.valueobject.OrderId;
import com.mpytc.navin.order.persistence.entity.OrderEntity;
import com.mpytc.navin.order.persistence.mapper.OrderPersistenceMapper;
import com.mpytc.navin.order.persistence.repository.OrderJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryAdapter implements OrderRepository {

    private final OrderJpaRepository orderJpaRepository;
    private final OrderPersistenceMapper orderPersistenceMapper;

    @Override
    @Transactional
    public Order saveOrder(Order order){
        // Existing order (e.g. PENDING -> PAID): update only the mutable fields on the
        // managed entity. Re-mapping the whole graph would create a new address row and
        // merge items whose composite id points at a detached OrderEntity, which fails.
        if (order.getId() != null) {
            Optional<OrderEntity> existing = orderJpaRepository.findById(order.getId().value());
            if (existing.isPresent()) {
                OrderEntity orderEntity = existing.get();
                orderEntity.setOrderStatus(order.getOrderStatus());
                orderEntity.setFailureMessages(orderPersistenceMapper.mapFailureMessages(order.getFailureMessages()));
                return orderPersistenceMapper.orderEntityToOrder(orderJpaRepository.save(orderEntity));
            }
        }

        //New order: map Order to OrderEntity
        OrderEntity orderEntity = orderPersistenceMapper.orderToOrderEntity(order);

        if (orderEntity.getOrderAddress() != null) {
            orderEntity.getOrderAddress().setOrder(orderEntity);
        }
        if (orderEntity.getItems() != null) {
            orderEntity.getItems().forEach(orderItemEntity -> orderItemEntity.setOrder(orderEntity));
        }

        OrderEntity saveOrderEntity = orderJpaRepository.save(orderEntity);

        //Map OrderEntity to Order
        return orderPersistenceMapper.orderEntityToOrder(saveOrderEntity);
    }

    @Override
    @Transactional(readOnly = true) // keep session open while mapping lazy 'items'
    public Optional<Order> findById(OrderId orderId) {
        return orderJpaRepository.findById(orderId.value())
                .map(orderPersistenceMapper::orderEntityToOrder);
    }
}
