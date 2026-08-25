package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.LoyaltyTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface LoyaltyTransactionRepository extends JpaRepository<LoyaltyTransaction, Long> {

	List<LoyaltyTransaction> findByCustomerId(Long customerId);

	List<LoyaltyTransaction> findByCustomerIdOrderByTransactionDateDesc(Long customerId);

	List<LoyaltyTransaction> findByCustomerIdAndTransactionType(Long customerId, String transactionType);

	List<LoyaltyTransaction> findByExpirationDateBefore(LocalDate date);
}
