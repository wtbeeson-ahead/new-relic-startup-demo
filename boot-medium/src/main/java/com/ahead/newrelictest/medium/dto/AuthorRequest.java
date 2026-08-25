package com.ahead.newrelictest.medium.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthorRequest(
		@NotBlank(message = "name is required") String name,
		@NotBlank(message = "country is required") String country
) {
}
