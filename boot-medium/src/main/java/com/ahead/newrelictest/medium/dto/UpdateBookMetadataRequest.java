package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.TargetAudience;

public record UpdateBookMetadataRequest(
		String shortDescription,
		String longDescription,
		String tableOfContents,
		String excerpt,
		String coverImageUrl,
		String backCoverText,
		TargetAudience targetAudience,
		String readingLevel
) {
}
