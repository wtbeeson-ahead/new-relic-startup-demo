package com.ahead.newrelictest.complex.dto;

import org.springframework.data.domain.Sort;

import java.math.BigDecimal;

public record ProductSearchRequest(
		String keyword,
		Long categoryId,
		BigDecimal minPrice,
		BigDecimal maxPrice,
		boolean inStockOnly,
		Double minRating,
		SortBy sortBy,
		Sort.Direction sortDirection,
		int page,
		int size
) {

	public enum SortBy {
		PRICE, NAME, NEWEST, RATING
	}

}
