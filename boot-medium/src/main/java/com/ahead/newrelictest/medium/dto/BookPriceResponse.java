package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.BookPrice;
import com.ahead.newrelictest.medium.entity.Currency;
import com.ahead.newrelictest.medium.entity.PriceType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BookPriceResponse(
		Long id,
		Long bookId,
		String bookTitle,
		PriceType priceType,
		BigDecimal amount,
		Currency currency,
		LocalDate effectiveFrom,
		LocalDate effectiveTo,
		Boolean active
) {
	public static BookPriceResponse from(BookPrice bookPrice) {
		return new BookPriceResponse(
				bookPrice.getId(),
				bookPrice.getBook().getId(),
				bookPrice.getBook().getTitle(),
				bookPrice.getPriceType(),
				bookPrice.getAmount(),
				bookPrice.getCurrency(),
				bookPrice.getEffectiveFrom(),
				bookPrice.getEffectiveTo(),
				bookPrice.getActive()
		);
	}
}
