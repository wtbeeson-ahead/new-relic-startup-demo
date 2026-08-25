package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.dto.ProductSearchRequest;
import com.ahead.newrelictest.complex.dto.ProductSearchResponse;
import com.ahead.newrelictest.complex.dto.ProductSummary;
import com.ahead.newrelictest.complex.entity.Product;
import com.ahead.newrelictest.complex.repository.ProductRepository;
import com.ahead.newrelictest.complex.repository.ProductSpecifications;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ProductSearchService {

	private final ProductRepository productRepository;

	public ProductSearchService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Cacheable(value = "productSearch", key = "#request")
	public ProductSearchResponse search(ProductSearchRequest request) {
		Specification<Product> spec = ProductSpecifications.build(request);
		Pageable pageable = PageRequest.of(request.page(), request.size(), toSort(request));

		Page<Product> page = productRepository.findAll(spec, pageable);
		List<ProductSummary> results = page.getContent().stream()
				.map(this::toSummary)
				.toList();

		return new ProductSearchResponse(results, page.getTotalElements(), page.getTotalPages(), page.getNumber(),
				page.getSize());
	}

	public List<ProductSummary> findRelated(Long productId) {
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new NoSuchElementException("Product not found: " + productId));

		if (product.getCategory() == null) {
			return List.of();
		}

		return productRepository.findTop5ByCategoryIdAndIdNot(product.getCategory().getId(), productId).stream()
				.map(this::toSummary)
				.toList();
	}

	private Sort toSort(ProductSearchRequest request) {
		Sort.Direction direction = request.sortDirection() != null ? request.sortDirection() : Sort.Direction.ASC;
		ProductSearchRequest.SortBy sortBy = request.sortBy() != null ? request.sortBy()
				: ProductSearchRequest.SortBy.NAME;

		String property = switch (sortBy) {
			case PRICE -> "price";
			case NEWEST -> "createdAt";
			case NAME -> "name";
			case RATING -> "averageRating";
		};

		return Sort.by(direction, property);
	}

	private ProductSummary toSummary(Product product) {
		return new ProductSummary(
				product.getId(),
				product.getName(),
				product.getDescription(),
				product.getPrice(),
				product.getStockQuantity(),
				product.getCategory() != null ? product.getCategory().getId() : null,
				product.getCategory() != null ? product.getCategory().getName() : null,
				product.getAverageRating(),
				product.getReviewCount());
	}

}
