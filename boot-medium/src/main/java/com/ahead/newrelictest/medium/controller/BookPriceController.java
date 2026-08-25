package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.BookPriceRequest;
import com.ahead.newrelictest.medium.dto.BookPriceResponse;
import com.ahead.newrelictest.medium.entity.PriceType;
import com.ahead.newrelictest.medium.service.PricingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/prices")
public class BookPriceController {

	private final PricingService pricingService;

	public BookPriceController(PricingService pricingService) {
		this.pricingService = pricingService;
	}

	@GetMapping
	public List<BookPriceResponse> findAll() {
		return pricingService.findAll();
	}

	@GetMapping("/{id}")
	public BookPriceResponse findById(@PathVariable Long id) {
		return pricingService.findById(id);
	}

	@GetMapping("/book/{bookId}")
	public List<BookPriceResponse> findByBookId(@PathVariable Long bookId) {
		return pricingService.findByBookId(bookId);
	}

	@GetMapping("/book/{bookId}/type/{priceType}")
	public BookPriceResponse findByBookIdAndPriceType(@PathVariable Long bookId, @PathVariable PriceType priceType) {
		return pricingService.getCurrentPrice(bookId, priceType);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public BookPriceResponse create(@Valid @RequestBody BookPriceRequest request) {
		return pricingService.create(request);
	}

	@PutMapping("/{id}")
	public BookPriceResponse update(@PathVariable Long id, @Valid @RequestBody BookPriceRequest request) {
		return pricingService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		pricingService.delete(id);
	}
}
