package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Long> {

	List<OrderStatusHistory> findByOrderIdOrderByChangedAtAsc(Long orderId);

}
