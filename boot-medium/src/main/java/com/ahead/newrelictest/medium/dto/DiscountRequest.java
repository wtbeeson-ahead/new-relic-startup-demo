package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.DiscountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

public record DiscountRequest(
		@NotBlank(message = "code is required") String code,
		@NotBlank(message = "name is required") String name,
		@NotNull(message = "discountType is required") DiscountType discountType,
		@NotNull(message = "value is required") @DecimalMin(value = "0.0", message = "value must be non-negative") BigDecimal value,
		BigDecimal minPurchaseAmount,
		BigDecimal maxDiscountAmount,
		LocalDateTime validFrom,
		LocalDateTime validTo,
		Integer usageLimit,
		Boolean active,
		Set<Long> applicableBookIds
) {
}
