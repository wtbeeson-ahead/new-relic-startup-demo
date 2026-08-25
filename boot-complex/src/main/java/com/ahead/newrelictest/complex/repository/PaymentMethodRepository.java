package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {

	List<PaymentMethod> findByCustomerId(Long customerId);

	Optional<PaymentMethod> findByCustomerIdAndIsDefaultTrue(Long customerId);

}
