package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.PublicationSchedule;
import com.ahead.newrelictest.medium.entity.TerritoryType;

import java.time.LocalDate;

public record PublicationScheduleResponse(
		Long id,
		Long bookId,
		String bookTitle,
		Long publisherId,
		String publisherName,
		LocalDate plannedPublicationDate,
		LocalDate actualPublicationDate,
		String format,
		Integer printRun,
		TerritoryType territory,
		String status,
		String notes
) {
	public static PublicationScheduleResponse from(PublicationSchedule schedule) {
		return new PublicationScheduleResponse(
				schedule.getId(),
				schedule.getBook().getId(),
				schedule.getBook().getTitle(),
				schedule.getPublisher().getId(),
				schedule.getPublisher().getName(),
				schedule.getPlannedPublicationDate(),
				schedule.getActualPublicationDate(),
				schedule.getFormat(),
				schedule.getPrintRun(),
				schedule.getTerritory(),
				schedule.getStatus(),
				schedule.getNotes()
		);
	}
}
