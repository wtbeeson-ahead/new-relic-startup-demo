package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.InventoryTransaction;
import com.ahead.newrelictest.medium.entity.TransactionType;

import java.time.LocalDateTime;

public record InventoryTransactionResponse(
		Long id,
		Long inventoryId,
		Long bookId,
		String bookTitle,
		String warehouseName,
		TransactionType type,
		Integer quantityChange,
		Integer quantityBefore,
		Integer quantityAfter,
		String reason,
		String referenceNumber,
		LocalDateTime transactionDate,
		String performedBy
) {
	public static InventoryTransactionResponse from(InventoryTransaction transaction) {
		return new InventoryTransactionResponse(
				transaction.getId(),
				transaction.getInventory().getId(),
				transaction.getInventory().getBook().getId(),
				transaction.getInventory().getBook().getTitle(),
				transaction.getInventory().getWarehouse().getName(),
				transaction.getType(),
				transaction.getQuantityChange(),
				transaction.getQuantityBefore(),
				transaction.getQuantityAfter(),
				transaction.getReason(),
				transaction.getReferenceNumber(),
				transaction.getTransactionDate(),
				transaction.getPerformedBy()
		);
	}
}
