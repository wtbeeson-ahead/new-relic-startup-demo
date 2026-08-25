package com.ahead.newrelictest.complex.dto;

import com.ahead.newrelictest.complex.entity.Customer;
import com.ahead.newrelictest.complex.entity.Promotion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;

public record PromotionRequest(
		@NotBlank(message = "name is required") String name,
		@NotNull(message = "type is required") Promotion.Type type,
		Long productId,
		Long categoryId,
		@NotNull(message = "discountType is required") Promotion.DiscountType discountType,
		@NotNull(message = "value is required") BigDecimal value,
		Integer minQuantity,
		Customer.Tier customerTier,
		Instant startsAt,
		Instant endsAt
) {
}
