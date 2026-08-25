package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Currency;
import com.ahead.newrelictest.medium.entity.SalesTransaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SalesTransactionResponse(
		Long id,
		LocalDateTime transactionDate,
		String orderNumber,
		Long bookId,
		String bookTitle,
		Long warehouseId,
		String warehouseName,
		Integer quantity,
		BigDecimal unitPrice,
		BigDecimal discountAmount,
		BigDecimal taxAmount,
		BigDecimal totalAmount,
		Currency currency
) {
	public static SalesTransactionResponse from(SalesTransaction transaction) {
		return new SalesTransactionResponse(
				transaction.getId(),
				transaction.getTransactionDate(),
				transaction.getOrder().getOrderNumber(),
				transaction.getBook().getId(),
				transaction.getBook().getTitle(),
				transaction.getWarehouse() != null ? transaction.getWarehouse().getId() : null,
				transaction.getWarehouse() != null ? transaction.getWarehouse().getName() : null,
				transaction.getQuantity(),
				transaction.getUnitPrice(),
				transaction.getDiscountAmount(),
				transaction.getTaxAmount(),
				transaction.getTotalAmount(),
				transaction.getCurrency()
		);
	}
}
