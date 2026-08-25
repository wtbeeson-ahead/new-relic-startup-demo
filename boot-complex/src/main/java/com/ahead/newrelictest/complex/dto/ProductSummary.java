package com.ahead.newrelictest.complex.dto;

import java.math.BigDecimal;

public record ProductSummary(
		Long id,
		String name,
		String description,
		BigDecimal price,
		int stockQuantity,
		Long categoryId,
		String categoryName,
		double averageRating,
		int reviewCount
) {
}
