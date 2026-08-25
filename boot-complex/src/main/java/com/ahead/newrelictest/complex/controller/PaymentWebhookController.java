package com.ahead.newrelictest.complex.controller;

import com.ahead.newrelictest.complex.dto.PaymentWebhookEvent;
import com.ahead.newrelictest.complex.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks/payments")
public class PaymentWebhookController {

	private final PaymentService paymentService;

	@Value("${app.payments.webhook-secret:dev-webhook-secret}")
	private String webhookSecret;

	public PaymentWebhookController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}

	@PostMapping
	public ResponseEntity<Void> receiveEvent(@RequestHeader(value = "X-Webhook-Secret", required = false) String secret,
			@Valid @RequestBody PaymentWebhookEvent event) {
		if (secret == null || !secret.equals(webhookSecret)) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		paymentService.handleWebhookEvent(event);
		return ResponseEntity.ok().build();
	}

}
