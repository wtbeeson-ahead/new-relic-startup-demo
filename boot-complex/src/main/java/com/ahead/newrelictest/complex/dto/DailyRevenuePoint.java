package com.ahead.newrelictest.complex.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailyRevenuePoint(
		LocalDate date,
		BigDecimal revenue,
		long orderCount
) {
}
