package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.PriceType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AddOrderItemRequest(
		@NotNull(message = "bookId is required") Long bookId,
		@NotNull(message = "quantity is required") @Min(value = 1, message = "quantity must be at least 1") Integer quantity,
		Long warehouseId,
		PriceType priceType
) {
}
