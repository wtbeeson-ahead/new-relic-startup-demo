package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

	List<Order> findByCustomerId(Long customerId);

	@Query("select o from Order o where o.placedAt >= :start and o.placedAt < :end and o.status <> :excludedStatus")
	List<Order> findNonCancelledBetween(@Param("start") Instant start, @Param("end") Instant end,
			@Param("excludedStatus") Order.Status excludedStatus);

	@Query("select o.customer.id as customerId, sum(o.total) as lifetimeValue, count(o) as orderCount " +
			"from Order o where o.status <> :excludedStatus group by o.customer.id order by sum(o.total) desc")
	List<Object[]> aggregateLifetimeValueByCustomer(@Param("excludedStatus") Order.Status excludedStatus);

}
