package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Currency;

import java.time.LocalDate;

public record UpdateCustomerRequest(
		String firstName,
		String lastName,
		String phone,
		LocalDate dateOfBirth,
		Currency preferredCurrency,
		String notes
) {
}
