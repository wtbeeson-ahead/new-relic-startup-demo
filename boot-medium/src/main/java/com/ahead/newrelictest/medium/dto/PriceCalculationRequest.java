package com.ahead.newrelictest.medium.dto;

import jakarta.validation.constraints.NotBlank;

public record PriceCalculationRequest(
		@NotBlank(message = "country is required") String country,
		String state
) {
}
