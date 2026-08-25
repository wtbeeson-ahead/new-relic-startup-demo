package com.ahead.newrelictest.complex.gateway;

public record GatewayAuthResult(
		boolean success,
		String transactionId,
		String failureReason
) {
}
