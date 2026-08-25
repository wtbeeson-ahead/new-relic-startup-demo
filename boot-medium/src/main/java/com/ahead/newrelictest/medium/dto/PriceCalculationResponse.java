package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Currency;

import java.math.BigDecimal;

public record PriceCalculationResponse(
		BigDecimal subtotal,
		BigDecimal discountAmount,
		String discountCode,
		BigDecimal taxAmount,
		BigDecimal totalAmount,
		Currency currency
) {
}
