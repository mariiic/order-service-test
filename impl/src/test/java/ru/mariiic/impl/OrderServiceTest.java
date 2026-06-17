package ru.mariiic.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;
import ru.mariiic.api.enums.OrderStatus;
import ru.mariiic.api.request.OrderItemRequest;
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
import ru.mariiic.impl.service.OrderService;
import ru.mariiic.impl.util.OrderStatusValidator;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private OrderItemMapper orderItemMapper;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private OrderStatusValidator orderStatusValidator;

    @InjectMocks
    private OrderService orderService;

    @Captor
    private ArgumentCaptor<Order> orderCaptor;
    @Captor
    private ArgumentCaptor<List<OrderItem>> itemsCaptor;

    @Test
    void createOrder_ShouldSaveOrderAndAllItems_WhenRequestIsValid() {
        OrderRequest request = new OrderRequest();
        request.setCustomerName("тест");

        UUID orderId = UUID.randomUUID();
        Long itemId = 11L;
        OrderItemRequest itemRequest = new OrderItemRequest();
        itemRequest.setProductName("клавиатура");
        itemRequest.setQuantity(1);
        itemRequest.setPrice(BigDecimal.valueOf(5000));
        request.setItems(List.of(itemRequest));

        Order savedOrder = new Order("тест");
        ReflectionTestUtils.setField(savedOrder, "id", orderId);
        OrderItem savedItem = new OrderItem("клавиатура", 1, BigDecimal.valueOf(5000), savedOrder);
        ReflectionTestUtils.setField(savedItem, "id", itemId);

        OrderResponse expectedResponse = OrderResponse.builder()
                .id(orderId)
                .customerName("тест")
                .status(OrderStatus.CREATED)
                .orderItems(List.of(OrderItemResponse.builder()
                        .id(itemId)
                        .productName("клавиатура")
                        .price(BigDecimal.valueOf(5000))
                        .quantity(1)
                        .build()))
                .totalQuantity(1)
                .totalPrice(BigDecimal.valueOf(5000))
                .build();

        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);
        when(orderItemMapper.toEntity(any(OrderItemRequest.class), eq(savedOrder))).thenReturn(savedItem);
        when(orderItemRepository.saveAll(anyList())).thenReturn(List.of(savedItem));
        when(orderMapper.toResponse(eq(savedOrder), anyList())).thenReturn(expectedResponse);

        OrderResponse result = orderService.createOrder(request);

        verify(orderRepository).save(orderCaptor.capture());
        Order actualSavedOrder = orderCaptor.getValue();

        assertNotNull(result);
        assertEquals("тест", actualSavedOrder.getCustomerName(), "Сервис записал не то имя клиента в сущность Order");
        assertEquals(OrderStatus.CREATED, actualSavedOrder.getStatus(), "Сервис должен был выставить статус CREATED");

        verify(orderItemRepository).saveAll(itemsCaptor.capture());
        List<OrderItem> actualSavedItems = itemsCaptor.getValue();

        assertEquals(1, actualSavedItems.size(), "Сервис должен был сохранить ровно 1 товар");
        OrderItem actualItem = actualSavedItems.get(0);
        assertEquals("клавиатура", actualItem.getProductName(), "Название товара перепутано или потеряно");
        assertEquals(1, actualItem.getQuantity());
        assertEquals(BigDecimal.valueOf(5000), actualItem.getPrice());

        assertEquals(actualSavedOrder.getCustomerName(), actualItem.getOrder().getCustomerName(), "Сервис не связал OrderItem с Order");

        verify(orderRepository, times(1)).save(any(Order.class));
        verify(orderItemMapper, times(1)).toEntity(any(OrderItemRequest.class), eq(savedOrder));
        verify(orderItemRepository, times(1)).saveAll(anyList());
        verify(orderMapper, times(1)).toResponse(eq(savedOrder), anyList());
    }

    @Test
    void getOrderById_ShouldReturnOrderResponse_WhenOrderExists() {
        UUID mockId = UUID.randomUUID();
        Order mockOrder = new Order("тест");
        ReflectionTestUtils.setField(mockOrder, "id", mockId);
        OrderResponse expectedResponse = OrderResponse.builder()
                .id(mockId)
                .customerName("тест")
                .build();

        when(orderRepository.findWithItemsById(mockId)).thenReturn(Optional.of(mockOrder));
        when(orderMapper.toResponse(mockOrder)).thenReturn(expectedResponse);

        OrderResponse result = orderService.getOrderById(mockId);

        assertNotNull(result);
        assertEquals(mockId, result.getId());
        assertEquals("тест", result.getCustomerName());
    }

    @Test
    void getOrderById_ShouldThrowNotFoundException_WhenOrderDoesNotExist() {
        UUID mockId = UUID.randomUUID();
        when(orderRepository.findWithItemsById(mockId)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderService.getOrderById(mockId));
    }

    @Test
    void getAll_ShouldReturnFilteredPage_WhenStatusIsProvided() {
        OrderStatus filterStatus = OrderStatus.PROCESSING;
        Pageable pageable = PageRequest.of(0, 10);

        Order order = new Order("тест");
        Page<Order> mockPage = new PageImpl<>(List.of(order));
        OrderResponse response = OrderResponse.builder().customerName("тест").build();

        when(orderRepository.findAllByStatus(filterStatus, pageable)).thenReturn(mockPage);
        when(orderMapper.toResponse(order)).thenReturn(response);
        Page<OrderResponse> result = orderService.getAll(filterStatus, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("тест", result.getContent().get(0).getCustomerName());
        verify(orderRepository, times(1)).findAllByStatus(filterStatus, pageable);
        verify(orderRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    void updateOrderStatus_ShouldUpdateAndSave_WhenTransitionIsValid() {
        UUID mockId = UUID.randomUUID();
        Order mockOrder = new Order("тест");
        ReflectionTestUtils.setField(mockOrder, "id", mockId);

        OrderStatus newStatus = OrderStatus.PROCESSING;
        OrderResponse expectedResponse = OrderResponse.builder().status(newStatus).build();

        when(orderRepository.findById(mockId)).thenReturn(Optional.of(mockOrder));
        when(orderStatusValidator.isValidTransition(OrderStatus.CREATED, newStatus)).thenReturn(true);
        when(orderMapper.toResponse(mockOrder)).thenReturn(expectedResponse);

        OrderResponse result = orderService.updateOrderStatus(mockId, newStatus);

        assertNotNull(result);
        assertEquals(newStatus, mockOrder.getStatus());
        verify(orderRepository, times(1)).save(mockOrder);
    }

    @Test
    void updateOrderStatus_ShouldThrowException_WhenTransitionIsInvalid() {
        UUID mockId = UUID.randomUUID();
        Order mockOrder = new Order("тест");
        ReflectionTestUtils.setField(mockOrder, "id", mockId);

        OrderStatus badStatus = OrderStatus.COMPLETED;

        when(orderRepository.findById(mockId)).thenReturn(Optional.of(mockOrder));
        when(orderStatusValidator.isValidTransition(OrderStatus.CREATED, badStatus)).thenReturn(false);

        assertThrows(ActionNotAllowedException.class, () -> orderService.updateOrderStatus(mockId, badStatus));
        verify(orderRepository, never()).save(any(Order.class));
    }
}
