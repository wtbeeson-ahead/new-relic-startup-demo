package com.ahead.newrelictest.complex.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerRequest(
		@NotBlank(message = "name is required") String name,
		@Email(message = "email must be valid") @NotBlank(message = "email is required") String email
) {
}
