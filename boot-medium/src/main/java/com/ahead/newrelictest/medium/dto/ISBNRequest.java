package com.ahead.newrelictest.medium.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ISBNRequest(
		@NotBlank(message = "isbn is required") String isbn,
		@NotNull(message = "bookId is required") Long bookId,
		@NotNull(message = "publisherId is required") Long publisherId,
		String format,
		LocalDate registrationDate,
		String notes
) {
}
