package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.Discount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DiscountRepository extends JpaRepository<Discount, Long> {

	Optional<Discount> findByCodeAndActiveTrue(String code);

	@Query("SELECT d FROM Discount d WHERE d.active = true " +
			"AND (d.validFrom IS NULL OR d.validFrom <= :now) " +
			"AND (d.validTo IS NULL OR d.validTo >= :now) " +
			"AND (d.usageLimit IS NULL OR d.usageCount < d.usageLimit)")
	List<Discount> findActiveDiscounts(@Param("now") LocalDateTime now);

	@Query("SELECT d FROM Discount d JOIN d.applicableBooks b WHERE b.id = :bookId AND d.active = true")
	List<Discount> findByApplicableBooksContaining(@Param("bookId") Long bookId);
}
