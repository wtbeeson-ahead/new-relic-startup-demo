package com.ahead.newrelictest.medium.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BookReviewRequest(
		@NotNull(message = "bookId is required") Long bookId,
		@NotNull(message = "rating is required")
		@Min(value = 1, message = "rating must be between 1 and 5")
		@Max(value = 5, message = "rating must be between 1 and 5")
		Integer rating,
		@NotBlank(message = "title is required") String title,
		String reviewText
) {
}
