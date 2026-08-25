package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.ISBN;

import java.time.LocalDate;

public record ISBNResponse(
		Long id,
		String isbn,
		Long bookId,
		String bookTitle,
		Long publisherId,
		String publisherName,
		String format,
		LocalDate registrationDate,
		Boolean active,
		String notes
) {
	public static ISBNResponse from(ISBN isbn) {
		return new ISBNResponse(
				isbn.getId(),
				isbn.getIsbn(),
				isbn.getBook().getId(),
				isbn.getBook().getTitle(),
				isbn.getPublisher().getId(),
				isbn.getPublisher().getName(),
				isbn.getFormat(),
				isbn.getRegistrationDate(),
				isbn.getActive(),
				isbn.getNotes()
		);
	}
}
