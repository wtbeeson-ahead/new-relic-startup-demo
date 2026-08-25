package com.ahead.newrelictest.complex.controller;

import com.ahead.newrelictest.complex.dto.ReviewRequest;
import com.ahead.newrelictest.complex.entity.Review;
import com.ahead.newrelictest.complex.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ReviewController {

	private final ReviewService reviewService;

	public ReviewController(ReviewService reviewService) {
		this.reviewService = reviewService;
	}

	@PostMapping("/products/{productId}/reviews")
	@ResponseStatus(HttpStatus.CREATED)
	public Review submit(@PathVariable Long productId, @Valid @RequestBody ReviewRequest request) {
		return reviewService.submit(productId, request);
	}

	@GetMapping("/products/{productId}/reviews")
	public List<Review> findByProduct(@PathVariable Long productId) {
		return reviewService.findByProduct(productId);
	}

	@GetMapping("/reviews/moderation")
	public List<Review> moderationQueue(@RequestParam(required = false) Review.Status status) {
		return reviewService.findAllForModeration(status);
	}

	@PutMapping("/reviews/{id}/flag")
	public Review flag(@PathVariable Long id) {
		return reviewService.flag(id);
	}

	@PutMapping("/reviews/{id}/remove")
	public Review remove(@PathVariable Long id) {
		return reviewService.remove(id);
	}

}
