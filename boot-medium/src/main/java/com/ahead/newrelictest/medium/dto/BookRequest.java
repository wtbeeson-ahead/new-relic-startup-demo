package com.ahead.newrelictest.medium.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BookRequest(
		@NotBlank(message = "title is required") String title,
		@Min(value = 0, message = "publicationYear must be positive") int publicationYear,
		@NotNull(message = "authorId is required") Long authorId
) {
}
