package com.ahead.newrelictest.complex.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record SupplierRequest(
		@NotBlank(message = "name is required") String name,
		@NotBlank(message = "contactEmail is required") @Email(message = "contactEmail must be valid") String contactEmail,
		@Min(value = 0, message = "leadTimeDays must be positive") int leadTimeDays
) {
}
