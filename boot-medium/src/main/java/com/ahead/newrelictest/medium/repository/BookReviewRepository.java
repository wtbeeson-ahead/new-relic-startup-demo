package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.BookReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookReviewRepository extends JpaRepository<BookReview, Long> {

	List<BookReview> findByBookId(Long bookId);

	List<BookReview> findByCustomerId(Long customerId);

	Optional<BookReview> findByBookIdAndCustomerId(Long bookId, Long customerId);

	List<BookReview> findByBookIdOrderByReviewDateDesc(Long bookId);

	List<BookReview> findByBookIdAndVerifiedTrue(Long bookId);

	boolean existsByBookIdAndCustomerId(Long bookId, Long customerId);

	long countByBookId(Long bookId);

	@Query("SELECT AVG(r.rating) FROM BookReview r WHERE r.book.id = :bookId")
	Double calculateAverageRating(@Param("bookId") Long bookId);

	@Query("SELECT r.rating, COUNT(r) FROM BookReview r WHERE r.book.id = :bookId GROUP BY r.rating")
	List<Object[]> getRatingDistribution(@Param("bookId") Long bookId);
}
