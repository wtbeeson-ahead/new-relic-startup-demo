package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Contract;
import com.ahead.newrelictest.medium.entity.ContractStatus;
import com.ahead.newrelictest.medium.entity.TerritoryType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ContractResponse(
		Long id,
		String contractId,
		Long publisherId,
		String publisherName,
		Long bookId,
		String bookTitle,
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
		String notes,
		LocalDateTime createdAt,
		LocalDateTime updatedAt,
		List<ContractRightsResponse> rights
) {
	public static ContractResponse from(Contract contract, List<ContractRightsResponse> rights) {
		return new ContractResponse(
				contract.getId(),
				contract.getContractId(),
				contract.getPublisher().getId(),
				contract.getPublisher().getName(),
				contract.getBook().getId(),
				contract.getBook().getTitle(),
				contract.getStatus(),
				contract.getStartDate(),
				contract.getEndDate(),
				contract.getRoyaltyPercentage(),
				contract.getAdvanceAmount(),
				contract.getAdvancePaid(),
				contract.getMinimumPrintRun(),
				contract.getTerritory(),
				contract.getSpecificTerritories(),
				contract.getExclusiveRights(),
				contract.getAutoRenewal(),
				contract.getNotes(),
				contract.getCreatedAt(),
				contract.getUpdatedAt(),
				rights
		);
	}
}
