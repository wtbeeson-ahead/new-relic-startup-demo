package com.ahead.newrelictest.complex.controller;

import com.ahead.newrelictest.complex.dto.CustomerRequest;
import com.ahead.newrelictest.complex.dto.NotificationPreferenceRequest;
import com.ahead.newrelictest.complex.dto.OrderHistoryRequest;
import com.ahead.newrelictest.complex.entity.Customer;
import com.ahead.newrelictest.complex.entity.Order;
import com.ahead.newrelictest.complex.service.CustomerService;
import com.ahead.newrelictest.complex.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

	private final CustomerService customerService;
	private final OrderService orderService;

	public CustomerController(CustomerService customerService, OrderService orderService) {
		this.customerService = customerService;
		this.orderService = orderService;
	}

	@GetMapping
	public List<Customer> findAll() {
		return customerService.findAll();
	}

	@GetMapping("/{id}")
	public Customer findById(@PathVariable Long id) {
		return customerService.findById(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Customer create(@Valid @RequestBody CustomerRequest request) {
		return customerService.create(request);
	}

	@GetMapping("/{customerId}/orders")
	public List<Order> orderHistory(@PathVariable Long customerId,
			@RequestParam(required = false) Order.Status status,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
		return orderService.search(new OrderHistoryRequest(customerId, status, from, to));
	}

	@PutMapping("/{id}/notification-preferences")
	public Customer updateNotificationPreferences(@PathVariable Long id,
			@Valid @RequestBody NotificationPreferenceRequest request) {
		return customerService.updateNotificationPreferences(id, request);
	}

}
