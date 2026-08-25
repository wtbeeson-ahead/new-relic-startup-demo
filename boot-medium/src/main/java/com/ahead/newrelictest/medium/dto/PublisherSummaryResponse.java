package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Publisher;
import com.ahead.newrelictest.medium.entity.PublisherStatus;
import com.ahead.newrelictest.medium.entity.PublisherType;

public record PublisherSummaryResponse(
		Long id,
		String publisherId,
		String name,
		PublisherType type,
		PublisherStatus status,
		String country
) {
	public static PublisherSummaryResponse from(Publisher publisher) {
		return new PublisherSummaryResponse(
				publisher.getId(),
				publisher.getPublisherId(),
				publisher.getName(),
				publisher.getType(),
				publisher.getStatus(),
				publisher.getCountry()
		);
	}
}
