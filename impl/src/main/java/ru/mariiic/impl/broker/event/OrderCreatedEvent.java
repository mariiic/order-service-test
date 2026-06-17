package ru.mariiic.impl.broker.event;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class OrderCreatedEvent {
    private UUID orderId;
    private String customerName;
    private BigDecimal totalAmount;
}
