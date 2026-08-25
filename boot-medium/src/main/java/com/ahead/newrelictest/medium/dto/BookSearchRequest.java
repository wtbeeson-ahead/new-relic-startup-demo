package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.EditionType;
import com.ahead.newrelictest.medium.entity.Language;
import com.ahead.newrelictest.medium.entity.TargetAudience;

import java.util.List;

public record BookSearchRequest(
		String title,
		String authorName,
		List<Long> categoryIds,
		List<Long> tagIds,
		Long seriesId,
		EditionType editionType,
		Language language,
		TargetAudience targetAudience,
		Integer minPublicationYear,
		Integer maxPublicationYear,
		Integer page,
		Integer size
) {
}
