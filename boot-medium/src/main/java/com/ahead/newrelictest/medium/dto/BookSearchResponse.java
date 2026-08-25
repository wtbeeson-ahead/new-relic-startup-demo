package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Book;

import java.util.List;
import java.util.stream.Collectors;

public record BookSearchResponse(
		Long id,
		String title,
		int publicationYear,
		String authorName,
		List<String> categoryNames,
		List<String> tagNames,
		String coverImageUrl
) {
	public static BookSearchResponse from(Book book) {
		String coverImageUrl = null;
		if (book.getMetadata() != null && book.getMetadata().getCoverImageUrl() != null) {
			coverImageUrl = book.getMetadata().getCoverImageUrl();
		} else if (!book.getEditions().isEmpty() && book.getEditions().get(0).getCoverImageUrl() != null) {
			coverImageUrl = book.getEditions().get(0).getCoverImageUrl();
		}

		return new BookSearchResponse(
				book.getId(),
				book.getTitle(),
				book.getPublicationYear(),
				book.getAuthor() != null ? book.getAuthor().getName() : null,
				book.getCategories().stream().map(c -> c.getName()).collect(Collectors.toList()),
				book.getTags().stream().map(t -> t.getName()).collect(Collectors.toList()),
				coverImageUrl
		);
	}
}
