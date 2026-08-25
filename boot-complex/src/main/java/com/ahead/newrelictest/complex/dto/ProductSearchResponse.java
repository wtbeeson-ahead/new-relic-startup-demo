package com.ahead.newrelictest.complex.dto;

import java.util.List;

public record ProductSearchResponse(
		List<ProductSummary> results,
		long totalElements,
		int totalPages,
		int page,
		int size
) {
}
