package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.RoyaltyPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface RoyaltyPaymentRepository extends JpaRepository<RoyaltyPayment, Long> {
	Optional<RoyaltyPayment> findByPaymentId(String paymentId);
	List<RoyaltyPayment> findByContractId(Long contractId);
	List<RoyaltyPayment> findByContractIdOrderByPaymentDateDesc(Long contractId);
	
	@Query("SELECT COALESCE(SUM(rp.netPayment), 0) FROM RoyaltyPayment rp WHERE rp.contract.id = :contractId")
	BigDecimal sumNetPaymentByContractId(@Param("contractId") Long contractId);
}
