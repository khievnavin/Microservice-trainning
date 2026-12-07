package com.mpytc.navin.order.domain.usecase;

import com.mpytc.navin.order.domain.dto.CreateOrderCommand;
import com.mpytc.navin.order.domain.dto.CreateOrderResult;
import com.mpytc.navin.order.domain.entity.Business;
import com.mpytc.navin.order.domain.entity.Order;
import com.mpytc.navin.order.domain.entity.Product;
import com.mpytc.navin.order.domain.event.OrderCreatedEvent;
import com.mpytc.navin.order.domain.exception.OrderDomainException;
import com.mpytc.navin.order.domain.mapper.OrderDomainMapper;
import com.mpytc.navin.order.domain.port.output.publisher.OrderCreatedMessagePublisher;
import com.mpytc.navin.order.domain.port.output.repository.BusinessRepository;
import com.mpytc.navin.order.domain.port.output.repository.CustomerRepository;
import com.mpytc.navin.order.domain.port.output.repository.OrderRepository;
import com.mpytc.navin.order.domain.service.OrderDomainService;
import com.mpytc.navin.order.domain.valueobject.BusinessId;
import com.mpytc.navin.order.domain.valueobject.Money;
import com.mpytc.navin.order.domain.valueobject.ProductId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.List;


@Component
@Slf4j  //lombok: create log object when compl
@RequiredArgsConstructor
public class CreateOrderUseCase {

    private final OrderDomainService orderDomainService;
    private final OrderDomainMapper orderDomainMapper;

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final BusinessRepository businessRepository;

    private final OrderCreatedMessagePublisher orderCreatedMessagePublisher;

    public CreateOrderResult execute(CreateOrderCommand createOrderCommand){
        log.info("executing createOrderUseCase:{}", createOrderCommand);

        //validate customer
        customerRepository.findCustomer(createOrderCommand.customerId())
                .orElseThrow(() -> new OrderDomainException(
                        "Customer not found with ID:"+
                                createOrderCommand.customerId()));

        //validate business
        List<Product> products = createOrderCommand.items().stream()
                .map(commandOrderItem -> Product.builder()
                        .id(new ProductId(commandOrderItem.productId()))
                        .price(new Money(commandOrderItem.price()))
                        .build())
                .toList();

        Business business = Business.builder()
                        .id(new BusinessId(createOrderCommand.businessId()))
                        .products(products)
                        .build();

        business = businessRepository.findBusiness(business)
                .orElseThrow(() -> new OrderDomainException("Business not found with ID:"+ createOrderCommand.businessId()));

        log.info("Found business: {}", business);

        //Invoke order domain logic
        Order order = orderDomainMapper.creatOrderCommandToOrder(createOrderCommand);
        OrderCreatedEvent orderCreatedEvent =orderDomainService.validateAndInitiateOrder(order, business);
        log.info("Order created event: {}", orderCreatedEvent.getOrder().getId());

        //save order into database
        Order savedOrder = orderRepository.saveOrder(order);
        if (savedOrder == null){
            throw new OrderDomainException("Order not saved into Database");
        }

        //publish event to message broker (topic: ecommerce_order)
        orderCreatedMessagePublisher.publish(orderCreatedEvent);

        return new CreateOrderResult(savedOrder.getId().value());

    }

}

//Insert, Update, Delete => Command - > Transaction
//Select -> Query -> Transaction read only
//Pattern: CQRS = Command Query Responsibility Segregation