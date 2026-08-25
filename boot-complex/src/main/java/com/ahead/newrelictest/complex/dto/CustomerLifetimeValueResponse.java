package com.ahead.newrelictest.complex.dto;

import com.ahead.newrelictest.complex.entity.Customer;

import java.math.BigDecimal;

public record CustomerLifetimeValueResponse(
		Long customerId,
		String name,
		String email,
		Customer.Tier tier,
		long totalOrders,
		BigDecimal lifetimeValue
) {
}
