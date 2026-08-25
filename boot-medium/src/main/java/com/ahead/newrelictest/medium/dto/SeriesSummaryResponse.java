package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Series;
import com.ahead.newrelictest.medium.entity.SeriesStatus;

public record SeriesSummaryResponse(
		Long id,
		String name,
		Integer totalVolumes,
		SeriesStatus status
) {
	public static SeriesSummaryResponse from(Series series) {
		return new SeriesSummaryResponse(
				series.getId(),
				series.getName(),
				series.getTotalVolumes(),
				series.getStatus()
		);
	}
}
