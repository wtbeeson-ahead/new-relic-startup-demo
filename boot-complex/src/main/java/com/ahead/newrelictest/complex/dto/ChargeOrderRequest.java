package com.ahead.newrelictest.complex.dto;

public record ChargeOrderRequest(
		Long paymentMethodId,
		String idempotencyKey
) {
}
