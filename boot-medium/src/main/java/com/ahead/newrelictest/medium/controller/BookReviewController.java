package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.BookRatingsSummary;
import com.ahead.newrelictest.medium.dto.BookReviewRequest;
import com.ahead.newrelictest.medium.dto.BookReviewResponse;
import com.ahead.newrelictest.medium.dto.UpdateReviewRequest;
import com.ahead.newrelictest.medium.service.BookReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/reviews")
public class BookReviewController {

	private final BookReviewService bookReviewService;

	public BookReviewController(BookReviewService bookReviewService) {
		this.bookReviewService = bookReviewService;
	}

	@GetMapping("/book/{bookId}")
	public List<BookReviewResponse> getBookReviews(@PathVariable Long bookId) {
		return bookReviewService.findByBookId(bookId);
	}

	@GetMapping("/customer/{customerId}")
	public List<BookReviewResponse> getCustomerReviews(@PathVariable Long customerId) {
		return bookReviewService.findByCustomerId(customerId);
	}

	@GetMapping("/{id}")
	public BookReviewResponse getReview(@PathVariable Long id) {
		return bookReviewService.findById(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public BookReviewResponse createReview(
			@RequestParam Long customerId,
			@Valid @RequestBody BookReviewRequest request
	) {
		return bookReviewService.create(customerId, request);
	}

	@PutMapping("/{id}")
	public BookReviewResponse updateReview(
			@PathVariable Long id,
			@RequestParam Long customerId,
			@Valid @RequestBody UpdateReviewRequest request
	) {
		return bookReviewService.update(id, customerId, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteReview(@PathVariable Long id, @RequestParam Long customerId) {
		bookReviewService.delete(id, customerId);
	}

	@PostMapping("/{id}/helpful")
	public BookReviewResponse markAsHelpful(@PathVariable Long id) {
		return bookReviewService.markAsHelpful(id);
	}

	@GetMapping("/book/{bookId}/summary")
	public BookRatingsSummary getRatingsSummary(@PathVariable Long bookId) {
		return bookReviewService.getRatingsSummary(bookId);
	}
}
