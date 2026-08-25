package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.OrderStatus;
import com.ahead.newrelictest.medium.entity.SalesOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {

	Optional<SalesOrder> findByOrderNumber(String orderNumber);

	List<SalesOrder> findByStatus(OrderStatus status);

	List<SalesOrder> findByCustomerEmail(String customerEmail);

	List<SalesOrder> findByOrderDateBetween(LocalDateTime start, LocalDateTime end);

	List<SalesOrder> findByStatusAndOrderDateBetween(OrderStatus status, LocalDateTime start, LocalDateTime end);

	List<SalesOrder> findByCustomerId(Long customerId);
}
