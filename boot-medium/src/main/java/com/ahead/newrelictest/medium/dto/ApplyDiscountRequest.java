package com.ahead.newrelictest.medium.dto;

import jakarta.validation.constraints.NotBlank;

public record ApplyDiscountRequest(
		@NotBlank(message = "discountCode is required") String discountCode
) {
}
