package com.ahead.newrelictest.medium.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record RoyaltyCalculationRequest(
		@NotNull(message = "contractId is required") Long contractId,
		@NotNull(message = "unitsSold is required") Integer unitsSold,
		@NotNull(message = "revenue is required") BigDecimal revenue
) {
}
