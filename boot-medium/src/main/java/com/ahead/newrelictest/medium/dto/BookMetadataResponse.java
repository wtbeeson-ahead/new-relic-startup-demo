package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.BookMetadata;
import com.ahead.newrelictest.medium.entity.TargetAudience;

import java.time.LocalDateTime;

public record BookMetadataResponse(
		Long id,
		Long bookId,
		String bookTitle,
		String shortDescription,
		String longDescription,
		String tableOfContents,
		String excerpt,
		String coverImageUrl,
		String backCoverText,
		TargetAudience targetAudience,
		String readingLevel,
		LocalDateTime createdAt,
		LocalDateTime updatedAt
) {
	public static BookMetadataResponse from(BookMetadata metadata) {
		return new BookMetadataResponse(
				metadata.getId(),
				metadata.getBook().getId(),
				metadata.getBook().getTitle(),
				metadata.getShortDescription(),
				metadata.getLongDescription(),
				metadata.getTableOfContents(),
				metadata.getExcerpt(),
				metadata.getCoverImageUrl(),
				metadata.getBackCoverText(),
				metadata.getTargetAudience(),
				metadata.getReadingLevel(),
				metadata.getCreatedAt(),
				metadata.getUpdatedAt()
		);
	}
}
