package com.ahead.newrelictest.medium.dto;

import jakarta.validation.constraints.NotBlank;

public record WarehouseRequest(
		@NotBlank(message = "name is required") String name,
		@NotBlank(message = "code is required") String code,
		String address,
		String city,
		String country,
		Boolean active
) {
}
