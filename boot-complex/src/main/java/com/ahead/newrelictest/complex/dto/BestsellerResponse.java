package com.ahead.newrelictest.complex.dto;

import java.math.BigDecimal;

public record BestsellerResponse(
		Long productId,
		String productName,
		long unitsSold,
		BigDecimal revenue
) {
}
