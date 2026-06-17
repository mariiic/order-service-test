package ru.mariiic.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.mariiic.api.enums.OrderStatus;
import ru.mariiic.api.request.OrderItemRequest;
import ru.mariiic.api.request.OrderRequest;
import ru.mariiic.impl.broker.event.OrderCreatedEvent;
import ru.mariiic.impl.broker.listener.OrderListener;
import ru.mariiic.impl.model.Order;
import ru.mariiic.impl.model.OrderItem;
import ru.mariiic.impl.repository.OrderItemRepository;
import ru.mariiic.impl.repository.OrderRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrderIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @MockitoSpyBean
    private OrderListener orderListener;

    @BeforeEach
    void setUp() {
        orderItemRepository.deleteAll();
        orderRepository.deleteAll();
        RabbitAdmin rabbitAdmin = new RabbitAdmin(rabbitTemplate.getConnectionFactory());
        rabbitAdmin.initialize();
    }

    @Test
    void fullOrderFlowIntegrationTest() throws Exception {
        OrderRequest request = new OrderRequest();
        request.setCustomerName("тест");

        OrderItemRequest item = new OrderItemRequest();
        item.setProductName("товар");
        item.setQuantity(2);
        item.setPrice(BigDecimal.valueOf(4500.00));
        request.setItems(List.of(item));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
        List<Order> savedOrders = orderRepository.findAll();
        assertEquals(1, savedOrders.size(), "заказ должен успешно сохраниться в базе данных");

        Order actualOrder = savedOrders.get(0);
        assertEquals("тест", actualOrder.getCustomerName(), "заказ должен успешно сохраниться в базе данных");

        List<OrderItem> savedItems = orderItemRepository.findAll();
        assertEquals(1, savedItems.size(), "товар заказа должен сохраниться в базе данных");
        assertEquals("товар", savedItems.get(0).getProductName(), "товар заказа должен сохраниться в базе данных");
        assertEquals(actualOrder.getId(), savedItems.get(0).getOrder().getId(), "товар должен сохраниться с корректным orderId");

        verify(orderListener, timeout(3000).times(1)).handleOrderCreated(any(OrderCreatedEvent.class));

        Order orderAfterRabbitProcessing = orderRepository.findById(actualOrder.getId())
                .orElseThrow(() -> new AssertionError("заказа нет в базе данных"));

        assertEquals(OrderStatus.PROCESSING, orderAfterRabbitProcessing.getStatus(),
                "после создания заказа должно отправляться и обрабатываться сообщение из RabbitMQ, и статус заказа изменяться на PROCESSING");
    }
}
