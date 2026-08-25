package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Currency;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(
		String customerId,
		String customerName,
		@Email(message = "customerEmail must be valid") String customerEmail,
		@NotNull(message = "currency is required") Currency currency,
		String taxCountry,
		String taxState,
		String notes
) {
}
