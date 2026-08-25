package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.Customer;
import com.ahead.newrelictest.medium.entity.CustomerStatus;
import com.ahead.newrelictest.medium.entity.LoyaltyTier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

	Optional<Customer> findByEmail(String email);

	Optional<Customer> findByCustomerId(String customerId);

	List<Customer> findByStatus(CustomerStatus status);

	List<Customer> findByLoyaltyTier(LoyaltyTier tier);

	List<Customer> findByEmailContainingIgnoreCase(String email);

	List<Customer> findByLastNameContainingIgnoreCase(String lastName);
}
