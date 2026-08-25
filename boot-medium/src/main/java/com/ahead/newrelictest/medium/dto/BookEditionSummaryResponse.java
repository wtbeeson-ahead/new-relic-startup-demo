package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.BookEdition;
import com.ahead.newrelictest.medium.entity.EditionType;
import com.ahead.newrelictest.medium.entity.Language;

public record BookEditionSummaryResponse(
		Long id,
		Long bookId,
		String bookTitle,
		EditionType editionType,
		String isbn13,
		Language language,
		Integer volumeNumber
) {
	public static BookEditionSummaryResponse from(BookEdition edition) {
		return new BookEditionSummaryResponse(
				edition.getId(),
				edition.getBook().getId(),
				edition.getBook().getTitle(),
				edition.getEditionType(),
				edition.getIsbn13(),
				edition.getLanguage(),
				edition.getVolumeNumber()
		);
	}
}
