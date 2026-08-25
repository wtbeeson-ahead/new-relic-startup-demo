package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.DiscountRequest;
import com.ahead.newrelictest.medium.dto.DiscountResponse;
import com.ahead.newrelictest.medium.service.DiscountService;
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
@RequestMapping("/api/discounts")
public class DiscountController {

	private final DiscountService discountService;

	public DiscountController(DiscountService discountService) {
		this.discountService = discountService;
	}

	@GetMapping
	public List<DiscountResponse> findAll() {
		return discountService.findAll();
	}

	@GetMapping("/{id}")
	public DiscountResponse findById(@PathVariable Long id) {
		return discountService.findById(id);
	}

	@GetMapping("/code/{code}")
	public DiscountResponse findByCode(@PathVariable String code) {
		return discountService.findByCode(code);
	}

	@GetMapping("/active")
	public List<DiscountResponse> findActiveDiscounts() {
		return discountService.findActiveDiscounts();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public DiscountResponse create(@Valid @RequestBody DiscountRequest request) {
		return discountService.create(request);
	}

	@PutMapping("/{id}")
	public DiscountResponse update(@PathVariable Long id, @Valid @RequestBody DiscountRequest request) {
		return discountService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		discountService.delete(id);
	}
}
