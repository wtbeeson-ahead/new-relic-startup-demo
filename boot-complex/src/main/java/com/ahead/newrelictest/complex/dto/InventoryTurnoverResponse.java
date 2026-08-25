package com.ahead.newrelictest.complex.dto;

public record InventoryTurnoverResponse(
		Long productId,
		String productName,
		long unitsSold,
		int currentStock,
		double turnoverRatio
) {
}
