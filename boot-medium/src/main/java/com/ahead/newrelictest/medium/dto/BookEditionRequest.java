package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.EditionType;
import com.ahead.newrelictest.medium.entity.Language;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BookEditionRequest(
		@NotNull(message = "bookId is required") Long bookId,
		@NotNull(message = "editionType is required") EditionType editionType,
		String isbn13,
		String isbn10,
		String format,
		Integer pageCount,
		@NotNull(message = "language is required") Language language,
		String dimensions,
		BigDecimal weight,
		LocalDate publishedDate,
		String coverImageUrl,
		Long seriesId,
		Integer volumeNumber
) {
}
