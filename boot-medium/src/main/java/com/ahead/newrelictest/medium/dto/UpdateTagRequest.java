package com.ahead.newrelictest.medium.dto;

public record UpdateTagRequest(
		String name,
		String description,
		String slug
) {
}
