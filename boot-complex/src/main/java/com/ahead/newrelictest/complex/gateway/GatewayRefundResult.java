package com.ahead.newrelictest.complex.gateway;

public record GatewayRefundResult(
		boolean success,
		String refundId,
		String failureReason
) {
}
