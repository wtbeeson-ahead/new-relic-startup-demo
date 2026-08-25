package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.ContractRights;
import com.ahead.newrelictest.medium.entity.RightsType;

import java.time.LocalDate;

public record ContractRightsResponse(
		Long id,
		RightsType rightsType,
		Boolean granted,
		LocalDate startDate,
		LocalDate endDate,
		String notes
) {
	public static ContractRightsResponse from(ContractRights rights) {
		return new ContractRightsResponse(
				rights.getId(),
				rights.getRightsType(),
				rights.getGranted(),
				rights.getStartDate(),
				rights.getEndDate(),
				rights.getNotes()
		);
	}
}
