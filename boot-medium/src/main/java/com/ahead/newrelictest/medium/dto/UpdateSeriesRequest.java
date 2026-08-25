package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.SeriesStatus;

public record UpdateSeriesRequest(
		String name,
		String description,
		Integer totalVolumes,
		SeriesStatus status
) {
}
