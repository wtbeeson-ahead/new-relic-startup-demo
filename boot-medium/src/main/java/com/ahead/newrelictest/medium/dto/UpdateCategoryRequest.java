package com.ahead.newrelictest.medium.dto;

public record UpdateCategoryRequest(
		String name,
		String description,
		String slug,
		Long parentId,
		Integer displayOrder
) {
}
