package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.RightsType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ContractRightsRequest(
		@NotNull(message = "rightsType is required") RightsType rightsType,
		@NotNull(message = "granted is required") Boolean granted,
		LocalDate startDate,
		LocalDate endDate,
		String notes
) {
}
