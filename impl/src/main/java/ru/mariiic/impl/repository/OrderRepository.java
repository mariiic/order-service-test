package ru.mariiic.impl.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.mariiic.api.enums.OrderStatus;
import ru.mariiic.impl.model.Order;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    @Query("select sum(i.price * i.quantity) from Order o join o.items i where o.customerName = :customerName")
    BigDecimal getAllOrdersAmountSumByCustomerName(@Param("customerName") String customerName);

    @EntityGraph(value = "Order.items")
    Optional<Order> findWithItemsById(UUID id);

    Page<Order> findAll(Pageable pageable);

    Page<Order> findAllByStatus(OrderStatus status, Pageable pageable);
}
