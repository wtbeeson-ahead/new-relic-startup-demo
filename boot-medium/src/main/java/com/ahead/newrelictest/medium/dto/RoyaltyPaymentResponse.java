package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Currency;
import com.ahead.newrelictest.medium.entity.RoyaltyPayment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record RoyaltyPaymentResponse(
		Long id,
		String paymentId,
		Long contractId,
		String contractNumber,
		LocalDate paymentDate,
		LocalDate periodStart,
		LocalDate periodEnd,
		Integer unitsSold,
		BigDecimal grossRevenue,
		BigDecimal royaltyRate,
		BigDecimal royaltyAmount,
		BigDecimal advanceDeduction,
		BigDecimal netPayment,
		Currency currency,
		String notes,
		LocalDateTime createdAt
) {
	public static RoyaltyPaymentResponse from(RoyaltyPayment payment) {
		return new RoyaltyPaymentResponse(
				payment.getId(),
				payment.getPaymentId(),
				payment.getContract().getId(),
				payment.getContract().getContractId(),
				payment.getPaymentDate(),
				payment.getPeriodStart(),
				payment.getPeriodEnd(),
				payment.getUnitsSold(),
				payment.getGrossRevenue(),
				payment.getRoyaltyRate(),
				payment.getRoyaltyAmount(),
				payment.getAdvanceDeduction(),
				payment.getNetPayment(),
				payment.getCurrency(),
				payment.getNotes(),
				payment.getCreatedAt()
		);
	}
}
