package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Tag;

import java.time.LocalDateTime;

public record TagResponse(
		Long id,
		String name,
		String description,
		String slug,
		Integer usageCount,
		LocalDateTime createdAt,
		LocalDateTime updatedAt
) {
	public static TagResponse from(Tag tag) {
		return new TagResponse(
				tag.getId(),
				tag.getName(),
				tag.getDescription(),
				tag.getSlug(),
				tag.getUsageCount(),
				tag.getCreatedAt(),
				tag.getUpdatedAt()
		);
	}
}
