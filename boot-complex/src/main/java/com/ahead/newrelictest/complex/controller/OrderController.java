package com.ahead.newrelictest.complex.controller;

import com.ahead.newrelictest.complex.dto.OrderRequest;
import com.ahead.newrelictest.complex.dto.UpdateOrderStatusRequest;
import com.ahead.newrelictest.complex.entity.Order;
import com.ahead.newrelictest.complex.entity.OrderStatusHistory;
import com.ahead.newrelictest.complex.service.OrderService;
import com.ahead.newrelictest.complex.service.OrderStatusService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;
	private final OrderStatusService orderStatusService;

	public OrderController(OrderService orderService, OrderStatusService orderStatusService) {
		this.orderService = orderService;
		this.orderStatusService = orderStatusService;
	}

	@GetMapping
	public List<Order> findAll() {
		return orderService.findAll();
	}

	@GetMapping("/{id}")
	public Order findById(@PathVariable Long id) {
		return orderService.findById(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Order create(@Valid @RequestBody OrderRequest request) {
		return orderService.create(request);
	}

	@PatchMapping("/{id}/status")
	public Order updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateOrderStatusRequest request) {
		return orderStatusService.transition(id, request.status(), request.note());
	}

	@GetMapping("/{id}/status-history")
	public List<OrderStatusHistory> statusHistory(@PathVariable Long id) {
		return orderStatusService.history(id);
	}

	@PostMapping("/{id}/cancel")
	public Order cancel(@PathVariable Long id) {
		return orderService.cancel(id);
	}

}
