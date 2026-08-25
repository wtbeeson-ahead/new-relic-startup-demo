package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.dto.ProductSearchRequest;
import com.ahead.newrelictest.complex.entity.Product;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public final class ProductSpecifications {

	private ProductSpecifications() {
	}

	public static Specification<Product> hasKeyword(String keyword) {
		return (root, query, cb) -> {
			String pattern = "%" + keyword.toLowerCase() + "%";
			return cb.or(
					cb.like(cb.lower(root.get("name")), pattern),
					cb.like(cb.lower(root.get("description")), pattern));
		};
	}

	public static Specification<Product> hasCategory(Long categoryId) {
		return (root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId);
	}

	public static Specification<Product> priceGreaterThanOrEqual(BigDecimal minPrice) {
		return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), minPrice);
	}

	public static Specification<Product> priceLessThanOrEqual(BigDecimal maxPrice) {
		return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), maxPrice);
	}

	public static Specification<Product> inStockOnly() {
		return (root, query, cb) -> cb.greaterThan(root.get("stockQuantity"), 0);
	}

	public static Specification<Product> hasMinRating(Double minRating) {
		return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("averageRating"), minRating);
	}

	public static Specification<Product> build(ProductSearchRequest request) {
		Specification<Product> spec = Specification.where((Specification<Product>) null);

		if (request.keyword() != null && !request.keyword().isBlank()) {
			spec = spec.and(hasKeyword(request.keyword()));
		}
		if (request.categoryId() != null) {
			spec = spec.and(hasCategory(request.categoryId()));
		}
		if (request.minPrice() != null) {
			spec = spec.and(priceGreaterThanOrEqual(request.minPrice()));
		}
		if (request.maxPrice() != null) {
			spec = spec.and(priceLessThanOrEqual(request.maxPrice()));
		}
		if (request.inStockOnly()) {
			spec = spec.and(inStockOnly());
		}
		if (request.minRating() != null) {
			spec = spec.and(hasMinRating(request.minRating()));
		}

		return spec;
	}

}
