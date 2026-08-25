package com.ahead.newrelictest.complex.dto;

import com.ahead.newrelictest.complex.entity.Customer;

import java.math.BigDecimal;

public record CustomerSegmentResponse(
		Customer.Tier tier,
		long customerCount,
		BigDecimal totalLifetimeValue,
		BigDecimal averageLifetimeValue
) {
}
