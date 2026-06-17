package ru.mariiic.impl.broker.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ru.mariiic.api.enums.OrderStatus;
import ru.mariiic.impl.broker.event.OrderCreatedEvent;
import ru.mariiic.impl.broker.utils.RabbitNamingsUtils;
import ru.mariiic.impl.service.OrderService;

@Component
@RequiredArgsConstructor
@EnableRabbit
@Slf4j
public class OrderListener {
    private final OrderService orderService;

    @RabbitListener(queues = RabbitNamingsUtils.ORDER_QUEUE)
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent {}", event);
        orderService.updateOrderStatus(event.getOrderId(), OrderStatus.PROCESSING);
    }
}
