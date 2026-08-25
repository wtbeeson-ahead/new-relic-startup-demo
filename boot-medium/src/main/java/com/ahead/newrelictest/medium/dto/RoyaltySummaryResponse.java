package com.ahead.newrelictest.medium.dto;

import java.math.BigDecimal;

public record RoyaltySummaryResponse(
		Long contractId,
		String contractNumber,
		Integer totalPayments,
		Integer totalUnitsSold,
		BigDecimal totalRoyaltyAmount,
		BigDecimal totalAdvanceDeduction,
		BigDecimal totalNetPayment,
		BigDecimal remainingAdvance
) {
}
