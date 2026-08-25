package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.RoyaltyCalculationRequest;
import com.ahead.newrelictest.medium.dto.RoyaltyPaymentRequest;
import com.ahead.newrelictest.medium.dto.RoyaltyPaymentResponse;
import com.ahead.newrelictest.medium.dto.RoyaltySummaryResponse;
import com.ahead.newrelictest.medium.service.RoyaltyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/royalties")
public class RoyaltyController {

	private final RoyaltyService royaltyService;

	public RoyaltyController(RoyaltyService royaltyService) {
		this.royaltyService = royaltyService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public RoyaltyPaymentResponse recordPayment(@Valid @RequestBody RoyaltyPaymentRequest request) {
		return royaltyService.recordPayment(request);
	}

	@GetMapping("/{id}")
	public RoyaltyPaymentResponse getPaymentById(@PathVariable Long id) {
		return royaltyService.getPaymentById(id);
	}

	@GetMapping("/contract/{contractId}")
	public List<RoyaltyPaymentResponse> getContractPayments(@PathVariable Long contractId) {
		return royaltyService.getPaymentsByContract(contractId);
	}

	@GetMapping("/contract/{contractId}/summary")
	public RoyaltySummaryResponse getContractSummary(@PathVariable Long contractId) {
		return royaltyService.getRoyaltySummary(contractId);
	}

	@GetMapping("/publisher/{publisherId}")
	public List<RoyaltyPaymentResponse> getPublisherRoyalties(@PathVariable Long publisherId) {
		return royaltyService.getPublisherRoyalties(publisherId);
	}

	@PostMapping("/calculate")
	public RoyaltySummaryResponse calculateRoyalty(@Valid @RequestBody RoyaltyCalculationRequest request) {
		return royaltyService.calculateRoyalty(request);
	}
}
