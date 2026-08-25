package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.BookPrice;
import com.ahead.newrelictest.medium.entity.PriceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookPriceRepository extends JpaRepository<BookPrice, Long> {

	List<BookPrice> findByBookIdAndActiveTrue(Long bookId);

	Optional<BookPrice> findByBookIdAndPriceTypeAndActiveTrue(Long bookId, PriceType priceType);

	@Query("SELECT bp FROM BookPrice bp WHERE bp.book.id = :bookId " +
			"AND bp.priceType = :priceType " +
			"AND bp.active = true " +
			"AND (bp.effectiveFrom IS NULL OR bp.effectiveFrom <= :date) " +
			"AND (bp.effectiveTo IS NULL OR bp.effectiveTo >= :date)")
	Optional<BookPrice> findCurrentPriceByBookIdAndPriceType(
			@Param("bookId") Long bookId,
			@Param("priceType") PriceType priceType,
			@Param("date") LocalDate date
	);

	List<BookPrice> findByPriceType(PriceType priceType);
}
