package com.ahead.newrelictest.complex.dto;

import java.math.BigDecimal;

public record RefundRequest(
		BigDecimal amount,
		String reason
) {
}
