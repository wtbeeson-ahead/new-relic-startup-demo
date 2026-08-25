package com.ahead.newrelictest.complex.controller;

import com.ahead.newrelictest.complex.dto.ChargeOrderRequest;
import com.ahead.newrelictest.complex.dto.RefundRequest;
import com.ahead.newrelictest.complex.entity.Payment;
import com.ahead.newrelictest.complex.entity.Refund;
import com.ahead.newrelictest.complex.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PaymentController {

	private final PaymentService paymentService;

	public PaymentController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}

	@GetMapping("/api/orders/{orderId}/payments")
	public List<Payment> findByOrder(@PathVariable Long orderId) {
		return paymentService.findByOrder(orderId);
	}

	@PostMapping("/api/orders/{orderId}/payments")
	@ResponseStatus(HttpStatus.CREATED)
	public Payment chargeOrder(@PathVariable Long orderId, @RequestBody(required = false) ChargeOrderRequest request) {
		return paymentService.chargeOrder(orderId, request != null ? request : new ChargeOrderRequest(null, null));
	}

	@PostMapping("/api/payments/{paymentId}/refunds")
	@ResponseStatus(HttpStatus.CREATED)
	public Refund refund(@PathVariable Long paymentId, @RequestBody(required = false) RefundRequest request) {
		return paymentService.refund(paymentId, request != null ? request : new RefundRequest(null, null));
	}

}
