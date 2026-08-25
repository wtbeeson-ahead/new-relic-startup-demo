package com.ahead.newrelictest.complex.controller;

import com.ahead.newrelictest.complex.dto.AddPaymentMethodRequest;
import com.ahead.newrelictest.complex.entity.PaymentMethod;
import com.ahead.newrelictest.complex.service.PaymentMethodService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customers/{customerId}/payment-methods")
public class PaymentMethodController {

	private final PaymentMethodService paymentMethodService;

	public PaymentMethodController(PaymentMethodService paymentMethodService) {
		this.paymentMethodService = paymentMethodService;
	}

	@GetMapping
	public List<PaymentMethod> list(@PathVariable Long customerId) {
		return paymentMethodService.list(customerId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PaymentMethod add(@PathVariable Long customerId, @Valid @RequestBody AddPaymentMethodRequest request) {
		return paymentMethodService.add(customerId, request);
	}

	@DeleteMapping("/{methodId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void remove(@PathVariable Long customerId, @PathVariable Long methodId) {
		paymentMethodService.remove(customerId, methodId);
	}

	@PutMapping("/{methodId}/default")
	public PaymentMethod setDefault(@PathVariable Long customerId, @PathVariable Long methodId) {
		return paymentMethodService.setDefault(customerId, methodId);
	}

}
