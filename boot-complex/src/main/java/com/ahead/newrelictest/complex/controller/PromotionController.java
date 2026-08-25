package com.ahead.newrelictest.complex.controller;

import com.ahead.newrelictest.complex.dto.PromotionRequest;
import com.ahead.newrelictest.complex.entity.Promotion;
import com.ahead.newrelictest.complex.service.PromotionService;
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
@RequestMapping("/api/promotions")
public class PromotionController {

	private final PromotionService promotionService;

	public PromotionController(PromotionService promotionService) {
		this.promotionService = promotionService;
	}

	@GetMapping
	public List<Promotion> findAll() {
		return promotionService.findAll();
	}

	@GetMapping("/{id}")
	public Promotion findById(@PathVariable Long id) {
		return promotionService.findById(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Promotion create(@Valid @RequestBody PromotionRequest request) {
		return promotionService.create(request);
	}

	@PutMapping("/{id}/deactivate")
	public Promotion deactivate(@PathVariable Long id) {
		return promotionService.deactivate(id);
	}

}
