package com.ahead.newrelictest.medium.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record WishlistRequest(
		@NotNull(message = "bookId is required") Long bookId,
		@Min(value = 1, message = "priority must be between 1 and 5")
		@Max(value = 5, message = "priority must be between 1 and 5")
		Integer priority,
		String notes
) {
}
