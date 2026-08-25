package com.ahead.newrelictest.medium.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TaxRateRequest(
		@NotBlank(message = "country is required") String country,
		String stateProvince,
		String city,
		@NotBlank(message = "taxType is required") String taxType,
		@NotNull(message = "rate is required") @DecimalMin(value = "0.0", message = "rate must be non-negative") @DecimalMax(value = "1.0", message = "rate must not exceed 1.0") BigDecimal rate,
		Boolean active
) {
}
