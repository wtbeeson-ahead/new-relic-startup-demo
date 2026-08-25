package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.entity.Customer;
import com.ahead.newrelictest.complex.entity.Discount;
import com.ahead.newrelictest.complex.entity.Product;
import com.ahead.newrelictest.complex.entity.Promotion;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Computes effective product pricing (time-limited sales, bulk-quantity discounts, and
 * customer-tier pricing) as well as coupon-code discounts applied at checkout.
 *
 * Promotions do not stack: for a given line item, the single promotion that yields the
 * lowest resulting unit price is applied.
 */
@Service
public class PricingService {

	public record PriceQuote(BigDecimal unitPrice, Long appliedPromotionId) {
	}

	public record CouponResult(BigDecimal discountAmount, String code) {
	}

	private final PromotionService promotionService;
	private final DiscountService discountService;

	public PricingService(PromotionService promotionService, DiscountService discountService) {
		this.promotionService = promotionService;
		this.discountService = discountService;
	}

	public PriceQuote calculateUnitPrice(Product product, Customer customer, int quantity) {
		BigDecimal basePrice = product.getPrice();

		List<Promotion> candidates = applicablePromotions(product, customer, quantity);

		BigDecimal bestPrice = basePrice;
		Long bestPromotionId = null;

		for (Promotion promotion : candidates) {
			BigDecimal candidatePrice = applyDiscount(basePrice, promotion.getDiscountType(), promotion.getValue());
			if (candidatePrice.compareTo(bestPrice) < 0) {
				bestPrice = candidatePrice;
				bestPromotionId = promotion.getId();
			}
		}

		return new PriceQuote(bestPrice, bestPromotionId);
	}

	public CouponResult applyCoupon(String code, Customer customer, BigDecimal orderSubtotal) {
		Discount discount = discountService.findActiveByCode(code)
				.orElseThrow(() -> new NoSuchElementException("Discount code not found or inactive: " + code));

		if (discount.getExpiresAt() != null && Instant.now().isAfter(discount.getExpiresAt())) {
			throw new IllegalStateException("Discount code has expired: " + code);
		}
		if (discount.getMaxRedemptions() != null && discount.getRedemptionCount() >= discount.getMaxRedemptions()) {
			throw new IllegalStateException("Discount code has reached its redemption limit: " + code);
		}
		if (discount.getMinOrderAmount() != null && orderSubtotal.compareTo(discount.getMinOrderAmount()) < 0) {
			throw new IllegalStateException(
					"Order subtotal does not meet the minimum required for discount code: " + code);
		}

		BigDecimal discountAmount = orderSubtotal.subtract(applyDiscount(orderSubtotal, discount.getType(), discount.getValue()));
		discountAmount = discountAmount.min(orderSubtotal).max(BigDecimal.ZERO);

		discountService.redeem(discount);

		return new CouponResult(discountAmount, discount.getCode());
	}

	private List<Promotion> applicablePromotions(Product product, Customer customer, int quantity) {
		Instant now = Instant.now();
		Long productId = product.getId();
		Long categoryId = product.getCategory() != null ? product.getCategory().getId() : null;

		return promotionService.findAllActive().stream()
				.filter(promotion -> matchesScope(promotion, productId, categoryId))
				.filter(promotion -> isApplicable(promotion, customer, quantity, now))
				.toList();
	}

	private boolean matchesScope(Promotion promotion, Long productId, Long categoryId) {
		Long promotionProductId = promotion.getProduct() != null ? promotion.getProduct().getId() : null;
		Long promotionCategoryId = promotion.getCategory() != null ? promotion.getCategory().getId() : null;

		if (promotionProductId != null) {
			return promotionProductId.equals(productId);
		}
		if (promotionCategoryId != null) {
			return promotionCategoryId.equals(categoryId);
		}
		return true;
	}

	private boolean isApplicable(Promotion promotion, Customer customer, int quantity, Instant now) {
		return switch (promotion.getType()) {
			case TIME_LIMITED_SALE -> withinWindow(promotion, now);
			case BULK_QUANTITY -> promotion.getMinQuantity() != null && quantity >= promotion.getMinQuantity();
			case TIER_PRICING -> customer != null && promotion.getCustomerTier() == customer.getTier();
		};
	}

	private boolean withinWindow(Promotion promotion, Instant now) {
		if (promotion.getStartsAt() != null && now.isBefore(promotion.getStartsAt())) {
			return false;
		}
		if (promotion.getEndsAt() != null && now.isAfter(promotion.getEndsAt())) {
			return false;
		}
		return true;
	}

	private BigDecimal applyDiscount(BigDecimal base, Promotion.DiscountType type, BigDecimal value) {
		BigDecimal result = switch (type) {
			case PERCENTAGE -> base.subtract(
					base.multiply(value).divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP));
			case FIXED_AMOUNT -> base.subtract(value);
		};
		return result.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
	}

	private BigDecimal applyDiscount(BigDecimal base, Discount.Type type, BigDecimal value) {
		BigDecimal result = switch (type) {
			case PERCENTAGE -> base.subtract(
					base.multiply(value).divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP));
			case FIXED_AMOUNT -> base.subtract(value);
		};
		return result.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
	}

}
