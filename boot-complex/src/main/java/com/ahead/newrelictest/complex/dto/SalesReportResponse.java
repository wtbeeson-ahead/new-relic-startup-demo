package com.ahead.newrelictest.complex.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record SalesReportResponse(
		LocalDate periodStart,
		LocalDate periodEnd,
		BigDecimal totalRevenue,
		long totalOrders,
		BigDecimal averageOrderValue,
		List<DailyRevenuePoint> revenueByDay
) {
}
