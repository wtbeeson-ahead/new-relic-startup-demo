package com.ahead.newrelictest.complex.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public record PaymentWebhookEvent(
		@NotBlank(message = "gatewayTransactionId is required") String gatewayTransactionId,
		@NotBlank(message = "eventType is required") String eventType,
		Instant occurredAt
) {
}
