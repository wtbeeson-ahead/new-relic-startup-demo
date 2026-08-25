package com.ahead.newrelictest.complex.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReviewRequest(
		@NotNull(message = "customerId is required") Long customerId,
		@Min(value = 1, message = "rating must be between 1 and 5")
		@Max(value = 5, message = "rating must be between 1 and 5") int rating,
		String title,
		@NotBlank(message = "comment is required") String comment
) {
}
