package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.TransactionType;
import jakarta.validation.constraints.NotNull;

public record StockAdjustmentRequest(
		@NotNull(message = "inventoryId is required") Long inventoryId,
		@NotNull(message = "quantityChange is required") Integer quantityChange,
		@NotNull(message = "type is required") TransactionType type,
		String reason,
		String referenceNumber
) {
}
