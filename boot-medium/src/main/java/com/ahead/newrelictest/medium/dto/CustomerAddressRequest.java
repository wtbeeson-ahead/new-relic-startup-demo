package com.ahead.newrelictest.medium.dto;

import jakarta.validation.constraints.NotBlank;

public record CustomerAddressRequest(
		@NotBlank(message = "addressType is required") String addressType,
		@NotBlank(message = "street1 is required") String street1,
		String street2,
		@NotBlank(message = "city is required") String city,
		String state,
		String postalCode,
		@NotBlank(message = "country is required") String country,
		Boolean isDefault
) {
}
