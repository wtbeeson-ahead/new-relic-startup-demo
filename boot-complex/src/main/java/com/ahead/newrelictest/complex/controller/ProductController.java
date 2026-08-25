package com.ahead.newrelictest.complex.controller;

import com.ahead.newrelictest.complex.dto.ProductRequest;
import com.ahead.newrelictest.complex.dto.ProductSearchRequest;
import com.ahead.newrelictest.complex.dto.ProductSearchResponse;
import com.ahead.newrelictest.complex.dto.ProductSummary;
import com.ahead.newrelictest.complex.entity.Product;
import com.ahead.newrelictest.complex.service.ProductSearchService;
import com.ahead.newrelictest.complex.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final ProductService productService;
	private final ProductSearchService productSearchService;

	public ProductController(ProductService productService, ProductSearchService productSearchService) {
		this.productService = productService;
		this.productSearchService = productSearchService;
	}

	@GetMapping
	public List<Product> findAll() {
		return productService.findAll();
	}

	@GetMapping("/{id}")
	public Product findById(@PathVariable Long id) {
		return productService.findById(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Product create(@Valid @RequestBody ProductRequest request) {
		return productService.create(request);
	}

	@GetMapping("/search")
	public ProductSearchResponse search(
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) Long categoryId,
			@RequestParam(required = false) BigDecimal minPrice,
			@RequestParam(required = false) BigDecimal maxPrice,
			@RequestParam(defaultValue = "false") boolean inStockOnly,
			@RequestParam(required = false) Double minRating,
			@RequestParam(defaultValue = "NAME") ProductSearchRequest.SortBy sortBy,
			@RequestParam(defaultValue = "ASC") Sort.Direction sortDirection,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		ProductSearchRequest request = new ProductSearchRequest(keyword, categoryId, minPrice, maxPrice,
				inStockOnly, minRating, sortBy, sortDirection, page, size);
		return productSearchService.search(request);
	}

	@GetMapping("/{id}/related")
	public List<ProductSummary> related(@PathVariable Long id) {
		return productSearchService.findRelated(id);
	}

}
