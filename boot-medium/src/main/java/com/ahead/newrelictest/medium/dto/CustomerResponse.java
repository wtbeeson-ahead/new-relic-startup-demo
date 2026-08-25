package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Currency;
import com.ahead.newrelictest.medium.entity.Customer;
import com.ahead.newrelictest.medium.entity.CustomerStatus;
import com.ahead.newrelictest.medium.entity.LoyaltyTier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record CustomerResponse(
		Long id,
		String customerId,
		String firstName,
		String lastName,
		String email,
		String phone,
		LocalDate dateOfBirth,
		LocalDateTime registrationDate,
		CustomerStatus status,
		Integer loyaltyPoints,
		LoyaltyTier loyaltyTier,
		BigDecimal totalSpent,
		Integer totalOrders,
		Currency preferredCurrency,
		String notes,
		LocalDateTime lastPurchaseDate,
		LocalDateTime createdAt,
		LocalDateTime updatedAt,
		List<CustomerAddressResponse> addresses
) {
	public static CustomerResponse from(Customer customer, List<CustomerAddressResponse> addresses) {
		return new CustomerResponse(
				customer.getId(),
				customer.getCustomerId(),
				customer.getFirstName(),
				customer.getLastName(),
				customer.getEmail(),
				customer.getPhone(),
				customer.getDateOfBirth(),
				customer.getRegistrationDate(),
				customer.getStatus(),
				customer.getLoyaltyPoints(),
				customer.getLoyaltyTier(),
				customer.getTotalSpent(),
				customer.getTotalOrders(),
				customer.getPreferredCurrency(),
				customer.getNotes(),
				customer.getLastPurchaseDate(),
				customer.getCreatedAt(),
				customer.getUpdatedAt(),
				addresses
		);
	}
}
