package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

	List<Wishlist> findByCustomerId(Long customerId);

	Optional<Wishlist> findByCustomerIdAndBookId(Long customerId, Long bookId);

	boolean existsByCustomerIdAndBookId(Long customerId, Long bookId);

	long countByCustomerId(Long customerId);
}
