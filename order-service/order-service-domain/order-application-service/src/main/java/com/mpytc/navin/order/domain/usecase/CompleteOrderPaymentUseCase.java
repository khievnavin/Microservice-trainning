package com.mpytc.navin.order.domain.usecase;

import com.mpytc.navin.order.domain.dto.CompleteOrderPaymentCommand;
import com.mpytc.navin.order.domain.entity.Order;
import com.mpytc.navin.order.domain.event.OrderPaidEvent;
import com.mpytc.navin.order.domain.exception.OrderDomainException;
import com.mpytc.navin.order.domain.port.output.repository.OrderRepository;
import com.mpytc.navin.order.domain.service.OrderDomainService;
import com.mpytc.navin.order.domain.valueobject.OrderId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class CompleteOrderPaymentUseCase {

    private final OrderRepository orderRepository;
    private final OrderDomainService orderDomainService;

    public void execute(CompleteOrderPaymentCommand completeOrderPaymentCommand) {
        log.info("Complete order payment");
        Order order = orderRepository.findById(new OrderId(UUID.fromString(completeOrderPaymentCommand.orderId())))
                .orElseThrow(() -> new OrderDomainException("Order could not be found!"));
        OrderPaidEvent orderPaidEvent = orderDomainService.payOrder(order);
        log.info("Order paid event: {}", orderPaidEvent);
        orderRepository.saveOrder(order);
    }

}
