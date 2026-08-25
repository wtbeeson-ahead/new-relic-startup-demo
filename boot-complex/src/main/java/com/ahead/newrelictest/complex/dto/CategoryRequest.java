package com.ahead.newrelictest.complex.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequest(
		@NotBlank(message = "name is required") String name
) {
}
