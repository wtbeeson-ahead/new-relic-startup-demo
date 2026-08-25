package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Series;
import com.ahead.newrelictest.medium.entity.SeriesStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public record SeriesResponse(
		Long id,
		String name,
		String description,
		Integer totalVolumes,
		SeriesStatus status,
		List<BookEditionSummaryResponse> editions,
		LocalDateTime createdAt,
		LocalDateTime updatedAt
) {
	public static SeriesResponse from(Series series) {
		return new SeriesResponse(
				series.getId(),
				series.getName(),
				series.getDescription(),
				series.getTotalVolumes(),
				series.getStatus(),
				series.getEditions().stream()
						.map(BookEditionSummaryResponse::from)
						.collect(Collectors.toList()),
				series.getCreatedAt(),
				series.getUpdatedAt()
		);
	}
}
