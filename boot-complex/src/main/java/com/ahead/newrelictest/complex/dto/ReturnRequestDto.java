package com.ahead.newrelictest.complex.dto;

import java.util.List;

public record ReturnRequestDto(
		String reason,
		List<ReturnItemRequest> items
) {

	public record ReturnItemRequest(
			Long orderItemId,
			int quantity
	) {
	}

}
