package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.LoyaltyTier;

import java.time.LocalDate;

public record LoyaltyBalanceResponse(
		Long customerId,
		Integer currentPoints,
		LoyaltyTier loyaltyTier,
		Integer pointsToNextTier,
		Integer lifetimePoints,
		Integer expiringPoints,
		LocalDate expirationDate
) {
}
