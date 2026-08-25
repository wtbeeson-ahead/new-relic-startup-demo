package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.PublisherStatus;
import com.ahead.newrelictest.medium.entity.PublisherType;

public record UpdatePublisherRequest(
		String name,
		String legalName,
		PublisherType type,
		PublisherStatus status,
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
