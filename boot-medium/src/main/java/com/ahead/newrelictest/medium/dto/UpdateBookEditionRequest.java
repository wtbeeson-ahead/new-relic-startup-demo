package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.EditionType;
import com.ahead.newrelictest.medium.entity.Language;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateBookEditionRequest(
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
		Long seriesId,
		Integer volumeNumber
) {
}
