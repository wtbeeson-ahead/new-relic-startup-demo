package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.WishlistRequest;
import com.ahead.newrelictest.medium.dto.WishlistResponse;
import com.ahead.newrelictest.medium.service.WishlistService;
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
@RequestMapping("/api/customers/{customerId}/wishlist")
public class WishlistController {

	private final WishlistService wishlistService;

	public WishlistController(WishlistService wishlistService) {
		this.wishlistService = wishlistService;
	}

	@GetMapping
	public List<WishlistResponse> getWishlist(@PathVariable Long customerId) {
		return wishlistService.findByCustomerId(customerId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public WishlistResponse addToWishlist(@PathVariable Long customerId, @Valid @RequestBody WishlistRequest request) {
		return wishlistService.addToWishlist(customerId, request);
	}

	@DeleteMapping("/{bookId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void removeFromWishlist(@PathVariable Long customerId, @PathVariable Long bookId) {
		wishlistService.removeFromWishlist(customerId, bookId);
	}

	@PutMapping("/{bookId}")
	public WishlistResponse updateWishlistItem(
			@PathVariable Long customerId,
			@PathVariable Long bookId,
			@Valid @RequestBody WishlistRequest request
	) {
		return wishlistService.updateWishlistItem(customerId, bookId, request);
	}

	@GetMapping("/check/{bookId}")
	public boolean checkInWishlist(@PathVariable Long customerId, @PathVariable Long bookId) {
		return wishlistService.isInWishlist(customerId, bookId);
	}
}
