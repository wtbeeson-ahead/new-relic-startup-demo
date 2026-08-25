package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Currency;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RoyaltyPaymentRequest(
		@NotNull(message = "contractId is required") Long contractId,
		@NotNull(message = "paymentDate is required") LocalDate paymentDate,
		@NotNull(message = "periodStart is required") LocalDate periodStart,
		@NotNull(message = "periodEnd is required") LocalDate periodEnd,
		@NotNull(message = "unitsSold is required") Integer unitsSold,
		BigDecimal grossRevenue,
		BigDecimal royaltyRate,
		BigDecimal royaltyAmount,
		BigDecimal advanceDeduction,
		BigDecimal netPayment,
		Currency currency,
		String notes
) {
}
