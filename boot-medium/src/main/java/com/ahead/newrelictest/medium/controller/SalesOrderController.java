package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.AddOrderItemRequest;
import com.ahead.newrelictest.medium.dto.ApplyDiscountRequest;
import com.ahead.newrelictest.medium.dto.CreateOrderRequest;
import com.ahead.newrelictest.medium.dto.PriceCalculationResponse;
import com.ahead.newrelictest.medium.dto.SalesOrderResponse;
import com.ahead.newrelictest.medium.dto.UpdateOrderStatusRequest;
import com.ahead.newrelictest.medium.entity.OrderStatus;
import com.ahead.newrelictest.medium.service.SalesOrderService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class SalesOrderController {

	private final SalesOrderService salesOrderService;

	public SalesOrderController(SalesOrderService salesOrderService) {
		this.salesOrderService = salesOrderService;
	}

	@GetMapping
	public List<SalesOrderResponse> findAll(
			@RequestParam(required = false) OrderStatus status,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate
	) {
		if (status != null) {
			return salesOrderService.findByStatus(status);
		} else if (startDate != null && endDate != null) {
			return salesOrderService.findByDateRange(startDate, endDate);
		} else {
			return salesOrderService.findAll();
		}
	}

	@GetMapping("/{id}")
	public SalesOrderResponse findById(@PathVariable Long id) {
		return salesOrderService.findById(id);
	}

	@GetMapping("/number/{orderNumber}")
	public SalesOrderResponse findByOrderNumber(@PathVariable String orderNumber) {
		return salesOrderService.findByOrderNumber(orderNumber);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public SalesOrderResponse createOrder(@Valid @RequestBody CreateOrderRequest request) {
		return salesOrderService.createOrder(request);
	}

	@PostMapping("/{id}/items")
	public SalesOrderResponse addItem(@PathVariable Long id, @Valid @RequestBody AddOrderItemRequest request) {
		return salesOrderService.addItem(id, request);
	}

	@DeleteMapping("/{id}/items/{itemId}")
	public SalesOrderResponse removeItem(@PathVariable Long id, @PathVariable Long itemId) {
		return salesOrderService.removeItem(id, itemId);
	}

	@PostMapping("/{id}/discount")
	public SalesOrderResponse applyDiscount(@PathVariable Long id, @Valid @RequestBody ApplyDiscountRequest request) {
		return salesOrderService.applyDiscount(id, request.discountCode());
	}

	@PutMapping("/{id}/status")
	public SalesOrderResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateOrderStatusRequest request) {
		return salesOrderService.updateStatus(id, request.status());
	}

	@PostMapping("/{id}/confirm")
	public SalesOrderResponse confirmOrder(@PathVariable Long id) {
		return salesOrderService.confirmOrder(id);
	}

	@PostMapping("/{id}/complete")
	public SalesOrderResponse completeOrder(@PathVariable Long id) {
		return salesOrderService.completeOrder(id);
	}

	@PostMapping("/{id}/cancel")
	public SalesOrderResponse cancelOrder(@PathVariable Long id) {
		return salesOrderService.cancelOrder(id);
	}

	@GetMapping("/{id}/calculate")
	public PriceCalculationResponse calculatePriceBreakdown(@PathVariable Long id) {
		return salesOrderService.calculatePriceBreakdown(id);
	}

	@GetMapping("/customer/{customerId}")
	public List<SalesOrderResponse> getCustomerOrders(@PathVariable Long customerId) {
		return salesOrderService.findByCustomerId(customerId);
	}
}
