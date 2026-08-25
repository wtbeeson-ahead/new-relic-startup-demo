package com.ahead.newrelictest.complex.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProductRequest(
		@NotBlank(message = "name is required") String name,
		String description,
		@NotNull @DecimalMin(value = "0.0", message = "price must be positive") BigDecimal price,
		@Min(value = 0, message = "stockQuantity must be positive") int stockQuantity,
		@NotNull(message = "categoryId is required") Long categoryId,
		@Min(value = 0, message = "reorderThreshold must be positive") Integer reorderThreshold,
		@Min(value = 0, message = "reorderQuantity must be positive") Integer reorderQuantity,
		Long preferredSupplierId
) {
}
