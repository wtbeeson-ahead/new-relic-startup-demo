package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Wishlist;

import java.time.LocalDateTime;

public record WishlistResponse(
		Long id,
		Long customerId,
		Long bookId,
		String bookTitle,
		String bookAuthor,
		LocalDateTime addedDate,
		Integer priority,
		String notes
) {
	public static WishlistResponse from(Wishlist wishlist) {
		return new WishlistResponse(
				wishlist.getId(),
				wishlist.getCustomer().getId(),
				wishlist.getBook().getId(),
				wishlist.getBook().getTitle(),
				wishlist.getBook().getAuthor() != null ? wishlist.getBook().getAuthor().getName() : null,
				wishlist.getAddedDate(),
				wishlist.getPriority(),
				wishlist.getNotes()
		);
	}
}
