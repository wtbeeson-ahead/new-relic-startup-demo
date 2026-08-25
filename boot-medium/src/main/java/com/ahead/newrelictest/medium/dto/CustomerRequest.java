package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Currency;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record CustomerRequest(
		@NotBlank(message = "firstName is required") String firstName,
		@NotBlank(message = "lastName is required") String lastName,
		@NotBlank(message = "email is required") @Email(message = "email must be valid") String email,
		String phone,
		LocalDate dateOfBirth,
		Currency preferredCurrency
) {
}
