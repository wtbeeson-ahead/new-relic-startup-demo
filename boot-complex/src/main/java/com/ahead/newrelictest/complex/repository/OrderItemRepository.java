package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.Order;
import com.ahead.newrelictest.complex.entity.OrderItem;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

	boolean existsByProductIdAndOrder_CustomerId(Long productId, Long customerId);

	@Query("select oi.product.id as productId, oi.product.name as productName, " +
			"sum(oi.quantity) as unitsSold, sum(oi.quantity * oi.unitPrice) as revenue " +
			"from OrderItem oi where oi.order.placedAt >= :start and oi.order.placedAt < :end " +
			"and oi.order.status <> :excludedStatus " +
			"group by oi.product.id, oi.product.name order by sum(oi.quantity) desc")
	List<Object[]> findTopSellingProducts(@Param("start") Instant start, @Param("end") Instant end,
			@Param("excludedStatus") Order.Status excludedStatus, Pageable pageable);

	@Query("select oi.product.id as productId, oi.product.name as productName, sum(oi.quantity) as unitsSold " +
			"from OrderItem oi where oi.order.placedAt >= :start and oi.order.placedAt < :end " +
			"and oi.order.status <> :excludedStatus group by oi.product.id, oi.product.name")
	List<Object[]> sumQuantitySoldByProduct(@Param("start") Instant start, @Param("end") Instant end,
			@Param("excludedStatus") Order.Status excludedStatus);

}
