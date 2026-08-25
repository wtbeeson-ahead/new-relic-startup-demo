package com.ahead.newrelictest.medium.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record RevenueReportResponse(
		LocalDateTime startDate,
		LocalDateTime endDate,
		BigDecimal totalRevenue,
		Integer totalTransactions,
		List<RevenueItem> items
) {
	public record RevenueItem(
			String label,
			BigDecimal revenue,
			Integer quantity
	) {
	}
}
