package com.ahead.newrelictest.complex.dto;

import com.ahead.newrelictest.complex.entity.Order;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(
		@NotNull(message = "status is required") Order.Status status,
		String note
) {
}
