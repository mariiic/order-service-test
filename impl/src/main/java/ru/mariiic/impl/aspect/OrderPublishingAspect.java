package ru.mariiic.impl.aspect;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import ru.mariiic.api.response.OrderResponse;
import ru.mariiic.impl.broker.event.OrderCreatedEvent;
import ru.mariiic.impl.broker.publisher.OrderPublisher;

@Aspect
@Component
@RequiredArgsConstructor
public class OrderPublishingAspect {
    private final OrderPublisher orderPublisher;

    @Pointcut("execution(* ru.mariiic.impl.controller.OrderController.createOrder(..))")
    public void orderCreatedMethod(){}

    @AfterReturning(
            value = "orderCreatedMethod()",
            returning = "orderResponse"
    )
    public void publishOrderAfterController(OrderResponse orderResponse) {
        OrderCreatedEvent rabbitEvent = OrderCreatedEvent.builder()
                .orderId(orderResponse.getId())
                .totalAmount(orderResponse.getTotalPrice())
                .customerName(orderResponse.getCustomerName())
                .build();
        orderPublisher.publishOrderCreated(rabbitEvent);
    }
}
