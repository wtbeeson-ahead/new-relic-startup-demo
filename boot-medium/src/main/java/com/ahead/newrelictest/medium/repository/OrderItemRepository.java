package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

	List<OrderItem> findByOrderId(Long orderId);

	List<OrderItem> findByBookId(Long bookId);
}
