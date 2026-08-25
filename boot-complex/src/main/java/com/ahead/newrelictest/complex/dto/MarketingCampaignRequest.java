package com.ahead.newrelictest.complex.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record MarketingCampaignRequest(
		@NotBlank(message = "subject is required") String subject,
		@NotBlank(message = "message is required") String message,
		List<Long> customerIds
) {
}
