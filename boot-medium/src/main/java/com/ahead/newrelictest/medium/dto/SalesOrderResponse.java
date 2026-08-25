package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Currency;
import com.ahead.newrelictest.medium.entity.OrderStatus;
import com.ahead.newrelictest.medium.entity.SalesOrder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public record SalesOrderResponse(
		Long id,
		String orderNumber,
		LocalDateTime orderDate,
		OrderStatus status,
		String customerId,
		String customerName,
		String customerEmail,
		BigDecimal subtotal,
		BigDecimal discountAmount,
		BigDecimal taxAmount,
		BigDecimal totalAmount,
		Currency currency,
		String appliedDiscountCode,
		String notes,
		String taxCountry,
		String taxState,
		List<OrderItemResponse> items
) {
	public static SalesOrderResponse from(SalesOrder order) {
		return new SalesOrderResponse(
				order.getId(),
				order.getOrderNumber(),
				order.getOrderDate(),
				order.getStatus(),
				order.getCustomerId(),
				order.getCustomerName(),
				order.getCustomerEmail(),
				order.getSubtotal(),
				order.getDiscountAmount(),
				order.getTaxAmount(),
				order.getTotalAmount(),
				order.getCurrency(),
				order.getAppliedDiscount() != null ? order.getAppliedDiscount().getCode() : null,
				order.getNotes(),
				order.getTaxCountry(),
				order.getTaxState(),
				order.getItems().stream()
						.map(OrderItemResponse::from)
						.collect(Collectors.toList())
		);
	}
}
