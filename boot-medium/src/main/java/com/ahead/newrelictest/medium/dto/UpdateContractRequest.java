package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.ContractStatus;
import com.ahead.newrelictest.medium.entity.TerritoryType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateContractRequest(
		ContractStatus status,
		LocalDate startDate,
		LocalDate endDate,
		BigDecimal royaltyPercentage,
		BigDecimal advanceAmount,
		BigDecimal advancePaid,
		Integer minimumPrintRun,
		TerritoryType territory,
		String specificTerritories,
		Boolean exclusiveRights,
		Boolean autoRenewal,
		String notes
) {
}
