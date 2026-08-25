package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Contract;
import com.ahead.newrelictest.medium.entity.ContractStatus;

import java.time.LocalDate;

public record ContractSummaryResponse(
		Long id,
		String contractId,
		String publisherName,
		String bookTitle,
		ContractStatus status,
		LocalDate startDate,
		LocalDate endDate
) {
	public static ContractSummaryResponse from(Contract contract) {
		return new ContractSummaryResponse(
				contract.getId(),
				contract.getContractId(),
				contract.getPublisher().getName(),
				contract.getBook().getTitle(),
				contract.getStatus(),
				contract.getStartDate(),
				contract.getEndDate()
		);
	}
}
