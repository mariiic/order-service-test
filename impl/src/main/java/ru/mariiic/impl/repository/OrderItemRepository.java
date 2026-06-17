package ru.mariiic.impl.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.mariiic.impl.model.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
