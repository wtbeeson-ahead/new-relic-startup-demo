package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

	List<Payment> findByOrderId(Long orderId);

	Optional<Payment> findByIdempotencyKey(String idempotencyKey);

	Optional<Payment> findByGatewayTransactionId(String gatewayTransactionId);

}
