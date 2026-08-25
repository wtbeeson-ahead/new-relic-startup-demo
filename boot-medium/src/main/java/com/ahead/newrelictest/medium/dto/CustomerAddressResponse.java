package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.CustomerAddress;

import java.time.LocalDateTime;

public record CustomerAddressResponse(
		Long id,
		Long customerId,
		String addressType,
		String street1,
		String street2,
		String city,
		String state,
		String postalCode,
		String country,
		Boolean isDefault,
		LocalDateTime createdAt
) {
	public static CustomerAddressResponse from(CustomerAddress address) {
		return new CustomerAddressResponse(
				address.getId(),
				address.getCustomer().getId(),
				address.getAddressType(),
				address.getStreet1(),
				address.getStreet2(),
				address.getCity(),
				address.getState(),
				address.getPostalCode(),
				address.getCountry(),
				address.getIsDefault(),
				address.getCreatedAt()
		);
	}
}
