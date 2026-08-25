package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.BookReview;

import java.time.LocalDateTime;

public record BookReviewResponse(
		Long id,
		Long customerId,
		String customerName,
		Long bookId,
		String bookTitle,
		Integer rating,
		String title,
		String reviewText,
		LocalDateTime reviewDate,
		Boolean verified,
		Integer helpfulCount,
		LocalDateTime updatedAt
) {
	public static BookReviewResponse from(BookReview review) {
		String customerName = review.getCustomer().getFirstName() + " " + review.getCustomer().getLastName();
		return new BookReviewResponse(
				review.getId(),
				review.getCustomer().getId(),
				customerName,
				review.getBook().getId(),
				review.getBook().getTitle(),
				review.getRating(),
				review.getTitle(),
				review.getReviewText(),
				review.getReviewDate(),
				review.getVerified(),
				review.getHelpfulCount(),
				review.getUpdatedAt()
		);
	}
}
