package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.PublisherType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PublisherRequest(
		@NotBlank(message = "name is required") String name,
		String legalName,
		@NotNull(message = "type is required") PublisherType type,
		Integer foundedYear,
		String country,
		String website,
		String email,
		String phone,
		String address,
		String city,
		String state,
		String postalCode,
		String taxId,
		String notes
) {
}
