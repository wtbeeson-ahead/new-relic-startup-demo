package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.OrderItem;

import java.math.BigDecimal;

public record OrderItemResponse(
		Long id,
		Long bookId,
		String bookTitle,
		Long warehouseId,
		String warehouseName,
		Integer quantity,
		BigDecimal unitPrice,
		BigDecimal discountAmount,
		BigDecimal taxAmount,
		BigDecimal lineTotal
) {
	public static OrderItemResponse from(OrderItem item) {
		return new OrderItemResponse(
				item.getId(),
				item.getBook().getId(),
				item.getBook().getTitle(),
				item.getWarehouse() != null ? item.getWarehouse().getId() : null,
				item.getWarehouse() != null ? item.getWarehouse().getName() : null,
				item.getQuantity(),
				item.getUnitPrice(),
				item.getDiscountAmount(),
				item.getTaxAmount(),
				item.getLineTotal()
		);
	}
}
