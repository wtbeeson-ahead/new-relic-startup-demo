package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Publisher;
import com.ahead.newrelictest.medium.entity.PublisherStatus;
import com.ahead.newrelictest.medium.entity.PublisherType;

import java.time.LocalDateTime;

public record PublisherResponse(
		Long id,
		String publisherId,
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
		String notes,
		LocalDateTime createdAt,
		LocalDateTime updatedAt
) {
	public static PublisherResponse from(Publisher publisher) {
		return new PublisherResponse(
				publisher.getId(),
				publisher.getPublisherId(),
				publisher.getName(),
				publisher.getLegalName(),
				publisher.getType(),
				publisher.getStatus(),
				publisher.getFoundedYear(),
				publisher.getCountry(),
				publisher.getWebsite(),
				publisher.getEmail(),
				publisher.getPhone(),
				publisher.getAddress(),
				publisher.getCity(),
				publisher.getState(),
				publisher.getPostalCode(),
				publisher.getTaxId(),
				publisher.getNotes(),
				publisher.getCreatedAt(),
				publisher.getUpdatedAt()
		);
	}
}
