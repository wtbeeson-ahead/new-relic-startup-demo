package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.LoyaltyBalanceResponse;
import com.ahead.newrelictest.medium.dto.LoyaltyTransactionResponse;
import com.ahead.newrelictest.medium.dto.RedeemPointsRequest;
import com.ahead.newrelictest.medium.service.LoyaltyService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customers/{customerId}/loyalty")
public class LoyaltyController {

	private final LoyaltyService loyaltyService;

	public LoyaltyController(LoyaltyService loyaltyService) {
		this.loyaltyService = loyaltyService;
	}

	@GetMapping("/balance")
	public LoyaltyBalanceResponse getBalance(@PathVariable Long customerId) {
		return loyaltyService.getBalance(customerId);
	}

	@GetMapping("/transactions")
	public List<LoyaltyTransactionResponse> getTransactionHistory(@PathVariable Long customerId) {
		return loyaltyService.getTransactionHistory(customerId);
	}

	@PostMapping("/redeem")
	public LoyaltyTransactionResponse redeemPoints(
			@PathVariable Long customerId,
			@Valid @RequestBody RedeemPointsRequest request
	) {
		return loyaltyService.redeemPoints(customerId, request);
	}
}
