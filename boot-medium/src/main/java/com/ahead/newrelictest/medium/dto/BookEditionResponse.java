package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.BookEdition;
import com.ahead.newrelictest.medium.entity.EditionType;
import com.ahead.newrelictest.medium.entity.Language;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BookEditionResponse(
		Long id,
		Long bookId,
		String bookTitle,
		EditionType editionType,
		String isbn13,
		String isbn10,
		String format,
		Integer pageCount,
		Language language,
		String dimensions,
		BigDecimal weight,
		LocalDate publishedDate,
		String coverImageUrl,
		SeriesSummaryResponse series,
		Integer volumeNumber,
		LocalDateTime createdAt,
		LocalDateTime updatedAt
) {
	public static BookEditionResponse from(BookEdition edition) {
		return new BookEditionResponse(
				edition.getId(),
				edition.getBook().getId(),
				edition.getBook().getTitle(),
				edition.getEditionType(),
				edition.getIsbn13(),
				edition.getIsbn10(),
				edition.getFormat(),
				edition.getPageCount(),
				edition.getLanguage(),
				edition.getDimensions(),
				edition.getWeight(),
				edition.getPublishedDate(),
				edition.getCoverImageUrl(),
				edition.getSeries() != null ? SeriesSummaryResponse.from(edition.getSeries()) : null,
				edition.getVolumeNumber(),
				edition.getCreatedAt(),
				edition.getUpdatedAt()
		);
	}
}
