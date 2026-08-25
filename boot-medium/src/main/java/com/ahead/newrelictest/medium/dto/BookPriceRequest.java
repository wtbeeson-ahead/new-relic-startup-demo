package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Currency;
import com.ahead.newrelictest.medium.entity.PriceType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BookPriceRequest(
		@NotNull(message = "bookId is required") Long bookId,
		@NotNull(message = "priceType is required") PriceType priceType,
		@NotNull(message = "amount is required") @DecimalMin(value = "0.0", message = "amount must be non-negative") BigDecimal amount,
		@NotNull(message = "currency is required") Currency currency,
		LocalDate effectiveFrom,
		LocalDate effectiveTo,
		Boolean active
) {
}
