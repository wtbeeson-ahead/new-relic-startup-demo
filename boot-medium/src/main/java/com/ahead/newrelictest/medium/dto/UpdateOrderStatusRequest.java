package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(
		@NotNull(message = "status is required") OrderStatus status
) {
}
