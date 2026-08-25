package com.ahead.newrelictest.complex.dto;

import com.ahead.newrelictest.complex.entity.Discount;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;

public record DiscountRequest(
		@NotBlank(message = "code is required") String code,
		@NotNull(message = "type is required") Discount.Type type,
		@NotNull(message = "value is required") BigDecimal value,
		BigDecimal minOrderAmount,
		Integer maxRedemptions,
		Instant expiresAt
) {
}
