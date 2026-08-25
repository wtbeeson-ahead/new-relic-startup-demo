package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.CustomerStatus;
import com.ahead.newrelictest.medium.entity.LoyaltyTier;

public record CustomerSearchRequest(
		String email,
		String lastName,
		CustomerStatus status,
		LoyaltyTier loyaltyTier
) {
}
