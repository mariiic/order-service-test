package ru.mariiic.impl.broker.publisher;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.stereotype.Component;
import ru.mariiic.impl.broker.event.OrderCreatedEvent;
import ru.mariiic.impl.broker.utils.RabbitNamingsUtils;

@Component
@RequiredArgsConstructor
public class OrderPublisher {
    private final AmqpTemplate amqpTemplate;

    public void publishOrderCreated(OrderCreatedEvent event) {
        amqpTemplate.convertAndSend(RabbitNamingsUtils.ORDER_EXCHANGE,
                RabbitNamingsUtils.ORDER_ROUTING_KEY,
                event,
                message -> {
                    message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                    return message;
                }
        );
    }
}
