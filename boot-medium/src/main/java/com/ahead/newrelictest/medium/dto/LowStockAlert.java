package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Inventory;

public record LowStockAlert(
		Long inventoryId,
		Long bookId,
		String bookTitle,
		String warehouseName,
		Integer currentStock,
		Integer reorderPoint,
		Integer reorderQuantity,
		Integer deficit
) {
	public static LowStockAlert from(Inventory inventory) {
		return new LowStockAlert(
				inventory.getId(),
				inventory.getBook().getId(),
				inventory.getBook().getTitle(),
				inventory.getWarehouse().getName(),
				inventory.getQuantityAvailable(),
				inventory.getReorderPoint(),
				inventory.getReorderQuantity(),
				inventory.getReorderPoint() - inventory.getQuantityAvailable()
		);
	}
}
