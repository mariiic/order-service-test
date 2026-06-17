package ru.mariiic.impl.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mariiic.api.enums.OrderStatus;
import ru.mariiic.api.request.OrderRequest;
import ru.mariiic.api.response.OrderItemResponse;
import ru.mariiic.api.response.OrderResponse;
import ru.mariiic.impl.exception.ActionNotAllowedException;
import ru.mariiic.impl.exception.OrderNotFoundException;
import ru.mariiic.impl.mapper.OrderItemMapper;
import ru.mariiic.impl.mapper.OrderMapper;
import ru.mariiic.impl.model.Order;
import ru.mariiic.impl.model.OrderItem;
import ru.mariiic.impl.repository.OrderItemRepository;
import ru.mariiic.impl.repository.OrderRepository;
import ru.mariiic.impl.util.OrderStatusValidator;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private  final OrderItemRepository orderItemRepository;

    private final OrderItemMapper orderItemMapper;
    private final OrderMapper orderMapper;

    private final OrderStatusValidator orderStatusValidator;

    @Transactional
    public OrderResponse createOrder(OrderRequest orderRequest) {
        Order order = orderRepository.save(new Order(orderRequest.getCustomerName()));
        List<OrderItem> orderItems = orderItemRepository.saveAll(
                orderRequest.getItems().stream()
                .map(orderItemRequest ->
                        /*new OrderItem(orderItemRequest.getProductName(),
                                orderItemRequest.getQuantity(),
                                orderItemRequest.getPrice(),
                                order)*/
                                orderItemMapper.toEntity(orderItemRequest, order)
                                )
                .toList()
        );
        List<OrderItemResponse> orderItemResponses = orderItems.stream()
                .map(orderItemMapper::toResponse)
                .toList();
        return orderMapper.toResponse(order, orderItems);
    }

    @Transactional
    public OrderResponse getOrderById(UUID id) {
        Order order = orderRepository.findWithItemsById(id).orElseThrow(() -> new OrderNotFoundException("Заказ с id %s не найден".formatted(id)));
        return orderMapper.toResponse(order);
    }

    @Transactional
    public Page<OrderResponse> getAll(OrderStatus status, Pageable pageable) {
        Page<Order> ordersPage;
        if (status != null) {
            ordersPage = orderRepository.findAllByStatus(status, pageable);
        } else {
            ordersPage = orderRepository.findAll(pageable);
        }
        return ordersPage.map(orderMapper::toResponse);
    }

    @Transactional
    public OrderResponse updateOrderStatus(UUID orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException("Заказ с id %s не найден".formatted(orderId)));
        OrderStatus oldStatus = order.getStatus();
        if (!orderStatusValidator.isValidTransition(oldStatus, status)) {
            throw new ActionNotAllowedException("cannot update order status from %s to %s".formatted(oldStatus, status));
        }
        order.updateOrderStatus(status);
        orderRepository.save(order);
        return orderMapper.toResponse(order);
    }
}
