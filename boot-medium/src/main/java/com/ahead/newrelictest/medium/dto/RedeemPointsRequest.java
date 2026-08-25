package com.ahead.newrelictest.medium.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RedeemPointsRequest(
		@NotNull(message = "points is required")
		@Min(value = 1, message = "points must be at least 1")
		Integer points,
		String description
) {
}
