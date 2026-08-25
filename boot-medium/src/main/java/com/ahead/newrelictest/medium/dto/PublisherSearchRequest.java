package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.PublisherStatus;
import com.ahead.newrelictest.medium.entity.PublisherType;

public record PublisherSearchRequest(
		String name,
		PublisherStatus status,
		PublisherType type,
		String country
) {
}
