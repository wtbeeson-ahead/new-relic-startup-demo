package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.TerritoryType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record PublicationScheduleRequest(
		@NotNull(message = "bookId is required") Long bookId,
		@NotNull(message = "publisherId is required") Long publisherId,
		LocalDate plannedPublicationDate,
		LocalDate actualPublicationDate,
		String format,
		Integer printRun,
		TerritoryType territory,
		String status,
		String notes
) {
}
