package com.ahead.newrelictest.medium.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record InventoryRequest(
		@NotNull(message = "bookId is required") Long bookId,
		@NotNull(message = "warehouseId is required") Long warehouseId,
		@Min(value = 0, message = "quantityAvailable must be non-negative") Integer quantityAvailable,
		@Min(value = 0, message = "quantityReserved must be non-negative") Integer quantityReserved,
		@Min(value = 0, message = "reorderPoint must be non-negative") Integer reorderPoint,
		@Min(value = 0, message = "reorderQuantity must be non-negative") Integer reorderQuantity
) {
}
