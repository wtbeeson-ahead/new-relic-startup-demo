package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Category;

public record CategorySummaryResponse(
		Long id,
		String name,
		String slug,
		Integer displayOrder
) {
	public static CategorySummaryResponse from(Category category) {
		return new CategorySummaryResponse(
				category.getId(),
				category.getName(),
				category.getSlug(),
				category.getDisplayOrder()
		);
	}
}
