package ru.mariiic.api.response;

import lombok.Builder;
import lombok.Data;
import ru.mariiic.api.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class OrderResponse {
    private UUID id;
    private String customerName;
    private OrderStatus status;
    private LocalDateTime orderDate;
    private List<OrderItemResponse> orderItems;
    private Integer totalQuantity;
    private BigDecimal totalPrice;
}
