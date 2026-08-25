package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.LoyaltyTransaction;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record LoyaltyTransactionResponse(
		Long id,
		Long customerId,
		String transactionType,
		Integer points,
		String description,
		Long relatedOrderId,
		LocalDateTime transactionDate,
		LocalDate expirationDate
) {
	public static LoyaltyTransactionResponse from(LoyaltyTransaction transaction) {
		return new LoyaltyTransactionResponse(
				transaction.getId(),
				transaction.getCustomer().getId(),
				transaction.getTransactionType(),
				transaction.getPoints(),
				transaction.getDescription(),
				transaction.getRelatedOrderId(),
				transaction.getTransactionDate(),
				transaction.getExpirationDate()
		);
	}
}
