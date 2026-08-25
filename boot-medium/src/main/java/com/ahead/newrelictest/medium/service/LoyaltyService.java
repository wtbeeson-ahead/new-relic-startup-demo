package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.LoyaltyBalanceResponse;
import com.ahead.newrelictest.medium.dto.LoyaltyTransactionResponse;
import com.ahead.newrelictest.medium.dto.RedeemPointsRequest;
import com.ahead.newrelictest.medium.entity.Customer;
import com.ahead.newrelictest.medium.entity.LoyaltyTier;
import com.ahead.newrelictest.medium.entity.LoyaltyTransaction;
import com.ahead.newrelictest.medium.exception.CustomerNotFoundException;
import com.ahead.newrelictest.medium.repository.CustomerRepository;
import com.ahead.newrelictest.medium.repository.LoyaltyTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LoyaltyService {

	private final LoyaltyTransactionRepository loyaltyTransactionRepository;
	private final CustomerRepository customerRepository;
	private final CustomerService customerService;

	public LoyaltyService(LoyaltyTransactionRepository loyaltyTransactionRepository,
						  CustomerRepository customerRepository,
						  CustomerService customerService) {
		this.loyaltyTransactionRepository = loyaltyTransactionRepository;
		this.customerRepository = customerRepository;
		this.customerService = customerService;
	}

	public LoyaltyBalanceResponse getBalance(Long customerId) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		List<LoyaltyTransaction> expiringTransactions = loyaltyTransactionRepository
				.findByCustomerIdAndTransactionType(customerId, "EARNED")
				.stream()
				.filter(t -> t.getExpirationDate() != null && 
						t.getExpirationDate().isAfter(LocalDate.now()) &&
						t.getExpirationDate().isBefore(LocalDate.now().plusMonths(3)))
				.collect(Collectors.toList());

		Integer expiringPoints = expiringTransactions.stream()
				.mapToInt(LoyaltyTransaction::getPoints)
				.sum();

		LocalDate earliestExpiration = expiringTransactions.stream()
				.map(LoyaltyTransaction::getExpirationDate)
				.min(LocalDate::compareTo)
				.orElse(null);

		Integer lifetimePoints = loyaltyTransactionRepository.findByCustomerIdAndTransactionType(customerId, "EARNED")
				.stream()
				.mapToInt(LoyaltyTransaction::getPoints)
				.sum();

		Integer pointsToNextTier = getPointsToNextTier(customerId);

		return new LoyaltyBalanceResponse(
				customerId,
				customer.getLoyaltyPoints(),
				customer.getLoyaltyTier(),
				pointsToNextTier,
				lifetimePoints,
				expiringPoints,
				earliestExpiration
		);
	}

	public List<LoyaltyTransactionResponse> getTransactionHistory(Long customerId) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		return loyaltyTransactionRepository.findByCustomerIdOrderByTransactionDateDesc(customerId).stream()
				.map(LoyaltyTransactionResponse::from)
				.collect(Collectors.toList());
	}

	@Transactional
	public LoyaltyTransactionResponse earnPoints(Long customerId, Integer points, String description, Long orderId) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		LoyaltyTransaction transaction = new LoyaltyTransaction();
		transaction.setCustomer(customer);
		transaction.setTransactionType("EARNED");
		transaction.setPoints(points);
		transaction.setDescription(description);
		transaction.setRelatedOrderId(orderId);
		transaction.setExpirationDate(LocalDate.now().plusYears(1));

		transaction = loyaltyTransactionRepository.save(transaction);

		customerService.updateLoyaltyPoints(customerId, points);

		return LoyaltyTransactionResponse.from(transaction);
	}

	@Transactional
	public LoyaltyTransactionResponse redeemPoints(Long customerId, RedeemPointsRequest request) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		if (customer.getLoyaltyPoints() < request.points()) {
			throw new IllegalArgumentException("Insufficient loyalty points. Available: " + customer.getLoyaltyPoints());
		}

		LoyaltyTransaction transaction = new LoyaltyTransaction();
		transaction.setCustomer(customer);
		transaction.setTransactionType("REDEEMED");
		transaction.setPoints(-request.points());
		transaction.setDescription(request.description() != null ? request.description() : "Points redeemed");

		transaction = loyaltyTransactionRepository.save(transaction);

		customerService.updateLoyaltyPoints(customerId, -request.points());

		return LoyaltyTransactionResponse.from(transaction);
	}

	public Integer calculatePointsForPurchase(BigDecimal amount) {
		return amount.intValue();
	}

	public Integer getPointsToNextTier(Long customerId) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		Integer currentPoints = customer.getLoyaltyPoints();
		LoyaltyTier currentTier = customer.getLoyaltyTier();

		return switch (currentTier) {
			case BRONZE -> 1000 - currentPoints;
			case SILVER -> 2500 - currentPoints;
			case GOLD -> 5000 - currentPoints;
			case PLATINUM -> 0;
		};
	}
}
