package com.ahead.newrelictest.complex.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Simulates a third-party payment gateway (e.g. Stripe/PayPal) without making any real
 * network calls. Randomly declines a configurable percentage of authorizations/refunds
 * so the rest of the application has realistic success/failure telemetry to work with.
 */
@Component
public class PaymentGatewayClient {

	private static final List<String> DECLINE_REASONS = List.of(
			"card_declined", "insufficient_funds", "expired_card", "processing_error");

	@Value("${app.payments.failure-rate:0.1}")
	private double failureRate;

	public GatewayAuthResult authorizeAndCapture(BigDecimal amount, String gatewayToken) {
		if (ThreadLocalRandom.current().nextDouble() < failureRate) {
			String reason = DECLINE_REASONS.get(ThreadLocalRandom.current().nextInt(DECLINE_REASONS.size()));
			return new GatewayAuthResult(false, null, reason);
		}
		return new GatewayAuthResult(true, "txn_" + UUID.randomUUID(), null);
	}

	public GatewayRefundResult refund(String gatewayTransactionId, BigDecimal amount) {
		if (ThreadLocalRandom.current().nextDouble() < failureRate) {
			return new GatewayRefundResult(false, null, "refund_failed");
		}
		return new GatewayRefundResult(true, "re_" + UUID.randomUUID(), null);
	}

}
