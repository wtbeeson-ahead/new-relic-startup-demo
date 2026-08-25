package com.ahead.newrelictest.medium.dto;

import java.util.Map;

public record BookRatingsSummary(
		Long bookId,
		Double averageRating,
		Long totalReviews,
		Map<Integer, Long> ratingDistribution
) {
}
