package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Inventory;

import java.time.LocalDateTime;

public record InventoryResponse(
		Long id,
		Long bookId,
		String bookTitle,
		Long warehouseId,
		String warehouseName,
		String warehouseCode,
		Integer quantityAvailable,
		Integer quantityReserved,
		Integer quantityOnHand,
		Integer reorderPoint,
		Integer reorderQuantity,
		Boolean lowStock,
		LocalDateTime lastRestocked,
		LocalDateTime updatedAt
) {
	public static InventoryResponse from(Inventory inventory) {
		return new InventoryResponse(
				inventory.getId(),
				inventory.getBook().getId(),
				inventory.getBook().getTitle(),
				inventory.getWarehouse().getId(),
				inventory.getWarehouse().getName(),
				inventory.getWarehouse().getCode(),
				inventory.getQuantityAvailable(),
				inventory.getQuantityReserved(),
				inventory.getQuantityOnHand(),
				inventory.getReorderPoint(),
				inventory.getReorderQuantity(),
				inventory.isLowStock(),
				inventory.getLastRestocked(),
				inventory.getUpdatedAt()
		);
	}
}
