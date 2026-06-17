package ru.mariiic.impl.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.RestController;
import ru.mariiic.api.OrderApi;
import ru.mariiic.api.enums.OrderStatus;
import ru.mariiic.api.request.OrderRequest;
import ru.mariiic.api.response.OrderResponse;
import ru.mariiic.impl.service.OrderService;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class OrderController implements OrderApi {
    private final OrderService orderService;

    @Override
    public OrderResponse createOrder(OrderRequest request) {
        return orderService.createOrder(request);
    }

    @Override
    public Page<OrderResponse> getOrders(OrderStatus status, Pageable pageable) {
        return orderService.getAll(status, pageable);
    }

    @Override
    public OrderResponse getOrderById(UUID id) {
        return orderService.getOrderById(id);
    }

    @Override
    public OrderResponse updateOrderStatus(UUID id, OrderStatus status) {
        return orderService.updateOrderStatus(id, status);
    }
}
