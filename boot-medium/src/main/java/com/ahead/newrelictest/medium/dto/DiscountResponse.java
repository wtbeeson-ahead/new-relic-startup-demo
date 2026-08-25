package com.ahead.newrelictest.medium.dto;

import com.ahead.newrelictest.medium.entity.Discount;
import com.ahead.newrelictest.medium.entity.DiscountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public record DiscountResponse(
		Long id,
		String code,
		String name,
		DiscountType discountType,
		BigDecimal value,
		BigDecimal minPurchaseAmount,
		BigDecimal maxDiscountAmount,
		LocalDateTime validFrom,
		LocalDateTime validTo,
		Integer usageLimit,
		Integer usageCount,
		Boolean active,
		List<Long> applicableBookIds
) {
	public static DiscountResponse from(Discount discount) {
		return new DiscountResponse(
				discount.getId(),
				discount.getCode(),
				discount.getName(),
				discount.getDiscountType(),
				discount.getValue(),
				discount.getMinPurchaseAmount(),
				discount.getMaxDiscountAmount(),
				discount.getValidFrom(),
				discount.getValidTo(),
				discount.getUsageLimit(),
				discount.getUsageCount(),
				discount.getActive(),
				discount.getApplicableBooks().stream()
						.map(book -> book.getId())
						.collect(Collectors.toList())
		);
	}
}
