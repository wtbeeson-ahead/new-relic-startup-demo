package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

	Optional<Cart> findByCustomerIdAndStatus(Long customerId, Cart.Status status);

	List<Cart> findByStatusAndUpdatedAtBefore(Cart.Status status, Instant threshold);

}
