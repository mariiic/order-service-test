package ru.mariiic.impl.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.mariiic.api.request.OrderItemRequest;
import ru.mariiic.api.response.OrderItemResponse;
import ru.mariiic.api.response.OrderResponse;
import ru.mariiic.impl.model.Order;
import ru.mariiic.impl.model.OrderItem;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {
    OrderItemResponse toResponse(OrderItem orderItem);

    @Mapping(target = "order", source = "order")
    OrderItem toEntity(OrderItemRequest orderItemRequest, Order order);
}
