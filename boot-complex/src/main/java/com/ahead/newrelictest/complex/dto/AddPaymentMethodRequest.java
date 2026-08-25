package com.ahead.newrelictest.complex.dto;

import com.ahead.newrelictest.complex.entity.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record AddPaymentMethodRequest(
		@NotNull(message = "type is required") PaymentMethod.Type type,
		@NotBlank(message = "brand is required") String brand,
		@NotBlank(message = "cardNumber is required") String cardNumber,
		@Min(value = 1, message = "expiryMonth must be between 1 and 12") @Max(value = 12, message = "expiryMonth must be between 1 and 12") int expiryMonth,
		@Min(value = 2000, message = "expiryYear must be valid") int expiryYear,
		boolean makeDefault
) {
}
