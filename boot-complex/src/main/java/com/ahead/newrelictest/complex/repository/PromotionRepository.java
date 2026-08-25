package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PromotionRepository extends JpaRepository<Promotion, Long> {

	List<Promotion> findByActiveTrueAndProductId(Long productId);

	List<Promotion> findByActiveTrueAndCategoryId(Long categoryId);

	List<Promotion> findByActiveTrueAndProductIdIsNullAndCategoryIdIsNull();

	List<Promotion> findByActiveTrue();

}
