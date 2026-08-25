package com.ahead.newrelictest.medium.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequest(
		@NotBlank(message = "name is required") String name,
		String description,
		@NotBlank(message = "slug is required") String slug,
		Long parentId,
		Integer displayOrder
) {
}
