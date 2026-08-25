package com.ahead.newrelictest.complex.controller;

import com.ahead.newrelictest.complex.dto.DiscountRequest;
import com.ahead.newrelictest.complex.entity.Discount;
import com.ahead.newrelictest.complex.service.DiscountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
	public List<Discount> findAll() {
		return discountService.findAll();
	}

	@GetMapping("/{id}")
	public Discount findById(@PathVariable Long id) {
		return discountService.findById(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Discount create(@Valid @RequestBody DiscountRequest request) {
		return discountService.create(request);
	}

	@PutMapping("/{id}/deactivate")
	public Discount deactivate(@PathVariable Long id) {
		return discountService.deactivate(id);
	}

}
