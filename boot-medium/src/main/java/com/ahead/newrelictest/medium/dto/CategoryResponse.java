package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Category;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public record CategoryResponse(
		Long id,
		String name,
		String description,
		String slug,
		Integer displayOrder,
		CategorySummaryResponse parent,
		List<CategorySummaryResponse> children,
		Integer bookCount,
		LocalDateTime createdAt,
		LocalDateTime updatedAt
) {
	public static CategoryResponse from(Category category) {
		return new CategoryResponse(
				category.getId(),
				category.getName(),
				category.getDescription(),
				category.getSlug(),
				category.getDisplayOrder(),
				category.getParentCategory() != null ? CategorySummaryResponse.from(category.getParentCategory()) : null,
				category.getChildCategories().stream()
						.map(CategorySummaryResponse::from)
						.collect(Collectors.toList()),
				category.getBooks() != null ? category.getBooks().size() : 0,
				category.getCreatedAt(),
				category.getUpdatedAt()
		);
	}
}
