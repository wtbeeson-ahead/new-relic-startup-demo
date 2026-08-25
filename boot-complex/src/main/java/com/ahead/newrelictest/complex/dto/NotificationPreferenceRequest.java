package com.ahead.newrelictest.complex.dto;

import jakarta.validation.constraints.NotNull;

public record NotificationPreferenceRequest(
		@NotNull(message = "orderUpdatesEnabled is required") Boolean orderUpdatesEnabled,
		@NotNull(message = "marketingEnabled is required") Boolean marketingEnabled
) {
}
