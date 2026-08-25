package com.ahead.newrelictest.complex.controller;

import com.ahead.newrelictest.complex.dto.AddCartItemRequest;
import com.ahead.newrelictest.complex.dto.ApplyCouponRequest;
import com.ahead.newrelictest.complex.dto.UpdateCartItemRequest;
import com.ahead.newrelictest.complex.entity.Cart;
import com.ahead.newrelictest.complex.entity.Order;
import com.ahead.newrelictest.complex.service.CartService;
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

@RestController
@RequestMapping("/api/customers/{customerId}/cart")
public class CartController {

	private final CartService cartService;

	public CartController(CartService cartService) {
		this.cartService = cartService;
	}

	@GetMapping
	public Cart getCart(@PathVariable Long customerId) {
		return cartService.getActiveCart(customerId);
	}

	@PostMapping("/items")
	@ResponseStatus(HttpStatus.CREATED)
	public Cart addItem(@PathVariable Long customerId, @Valid @RequestBody AddCartItemRequest request) {
		return cartService.addItem(customerId, request);
	}

	@PutMapping("/items/{itemId}")
	public Cart updateItem(@PathVariable Long customerId, @PathVariable Long itemId,
			@Valid @RequestBody UpdateCartItemRequest request) {
		return cartService.updateItemQuantity(customerId, itemId, request);
	}

	@DeleteMapping("/items/{itemId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void removeItem(@PathVariable Long customerId, @PathVariable Long itemId) {
		cartService.removeItem(customerId, itemId);
	}

	@DeleteMapping
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void clearCart(@PathVariable Long customerId) {
		cartService.clearCart(customerId);
	}

	@PostMapping("/checkout")
	@ResponseStatus(HttpStatus.CREATED)
	public Order checkout(@PathVariable Long customerId) {
		return cartService.checkout(customerId);
	}

	@PostMapping("/coupon")
	public Cart applyCoupon(@PathVariable Long customerId, @Valid @RequestBody ApplyCouponRequest request) {
		return cartService.applyCoupon(customerId, request.code());
	}

	@DeleteMapping("/coupon")
	public Cart removeCoupon(@PathVariable Long customerId) {
		return cartService.removeCoupon(customerId);
	}

}
