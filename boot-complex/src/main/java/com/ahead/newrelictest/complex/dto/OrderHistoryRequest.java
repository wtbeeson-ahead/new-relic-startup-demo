package com.ahead.newrelictest.complex.dto;

import com.ahead.newrelictest.complex.entity.Order;

import java.time.Instant;

public record OrderHistoryRequest(
		Long customerId,
		Order.Status status,
		Instant from,
		Instant to
) {
}
