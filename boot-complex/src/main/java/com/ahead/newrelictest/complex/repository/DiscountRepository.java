package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.Discount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DiscountRepository extends JpaRepository<Discount, Long> {

	Optional<Discount> findByCodeIgnoreCaseAndActiveTrue(String code);

}
