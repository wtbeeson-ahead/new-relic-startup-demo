package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.dto.OrderHistoryRequest;
import com.ahead.newrelictest.complex.entity.Order;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;

public final class OrderSpecifications {

	private OrderSpecifications() {
	}

	public static Specification<Order> hasCustomer(Long customerId) {
		return (root, query, cb) -> cb.equal(root.get("customer").get("id"), customerId);
	}

	public static Specification<Order> hasStatus(Order.Status status) {
		return (root, query, cb) -> cb.equal(root.get("status"), status);
	}

	public static Specification<Order> placedAfter(Instant from) {
		return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("placedAt"), from);
	}

	public static Specification<Order> placedBefore(Instant to) {
		return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("placedAt"), to);
	}

	public static Specification<Order> build(OrderHistoryRequest request) {
		Specification<Order> spec = Specification.where((Specification<Order>) null);

		if (request.customerId() != null) {
			spec = spec.and(hasCustomer(request.customerId()));
		}
		if (request.status() != null) {
			spec = spec.and(hasStatus(request.status()));
		}
		if (request.from() != null) {
			spec = spec.and(placedAfter(request.from()));
		}
		if (request.to() != null) {
			spec = spec.and(placedBefore(request.to()));
		}

		return spec;
	}

}
