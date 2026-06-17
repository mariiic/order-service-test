package ru.mariiic.impl.model;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import ru.mariiic.api.enums.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Getter
@NamedEntityGraph(
        name = "Order.items",
        attributeNodes = {
                @NamedAttributeNode("items"),
        })
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false)
    private String customerName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime orderDate;

    @OneToMany(mappedBy = "order", fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    private List<OrderItem> items;

    protected Order() {}

    public Order(String customerName) {
        this.customerName = customerName;
        this.status = OrderStatus.CREATED;
        this.orderDate = LocalDateTime.now();
    }

    public void updateOrderStatus(OrderStatus status) {
        this.status = status;
    }
}
