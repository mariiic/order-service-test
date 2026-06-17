package ru.mariiic.impl.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import ru.mariiic.api.response.OrderItemResponse;
import ru.mariiic.api.response.OrderResponse;
import ru.mariiic.impl.model.Order;
import ru.mariiic.impl.model.OrderItem;

import java.math.BigDecimal;
import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "orderItems", source = "orderItems")
    @Mapping(target = "totalQuantity", source = "orderItems", qualifiedByName = "calculateTotalQuantity")
    @Mapping(target = "totalPrice", source = "orderItems", qualifiedByName = "calculateTotalPrice")
    OrderResponse toResponse(Order order, List<OrderItem> orderItems);

    OrderItemResponse toOrderItemResponse(OrderItem orderItem);

    @Mapping(target = "orderItems", source = "items")
    @Mapping(target = "totalQuantity", source = "items", qualifiedByName = "calculateTotalQuantity")
    @Mapping(target = "totalPrice", source = "items", qualifiedByName = "calculateTotalPrice")
    OrderResponse toResponse(Order order);

    @Named("calculateTotalQuantity")
    default Integer calculateTotalQuantity(List<OrderItem> items) {
        if (items == null) {
            return 0;
        }
        return items.stream()
                .mapToInt(OrderItem::getQuantity)
                .sum();
    }

    @Named("calculateTotalPrice")
    default BigDecimal calculateTotalPrice(List<OrderItem> items) {
        if (items == null) {
            return BigDecimal.ZERO;
        }
        return items.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
