package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

	List<Review> findByProductIdAndStatus(Long productId, Review.Status status);

	List<Review> findByStatus(Review.Status status);

	Optional<Review> findByProductIdAndCustomerId(Long productId, Long customerId);

	@Query("select avg(r.rating) from Review r where r.product.id = :productId and r.status = 'VISIBLE'")
	Double findAverageRating(@Param("productId") Long productId);

	long countByProductIdAndStatus(Long productId, Review.Status status);

}
