package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.SeriesStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SeriesRequest(
		@NotBlank(message = "name is required") String name,
		String description,
		Integer totalVolumes,
		@NotNull(message = "status is required") SeriesStatus status
) {
}
