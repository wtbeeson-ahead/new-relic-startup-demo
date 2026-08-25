package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.TerritoryType;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContractRequest(
		@NotNull(message = "publisherId is required") Long publisherId,
		@NotNull(message = "bookId is required") Long bookId,
		@NotNull(message = "startDate is required") LocalDate startDate,
		LocalDate endDate,
		BigDecimal royaltyPercentage,
		BigDecimal advanceAmount,
		Integer minimumPrintRun,
		TerritoryType territory,
		String specificTerritories,
		Boolean exclusiveRights,
		Boolean autoRenewal,
		String notes
) {
}
