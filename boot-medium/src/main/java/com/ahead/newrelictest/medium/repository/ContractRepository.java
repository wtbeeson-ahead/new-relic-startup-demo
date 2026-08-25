package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.Contract;
import com.ahead.newrelictest.medium.entity.ContractStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ContractRepository extends JpaRepository<Contract, Long> {
	Optional<Contract> findByContractId(String contractId);
	List<Contract> findByPublisherId(Long publisherId);
	List<Contract> findByBookId(Long bookId);
	List<Contract> findByStatus(ContractStatus status);
	List<Contract> findByPublisherIdAndStatus(Long publisherId, ContractStatus status);
	
	@Query("SELECT c FROM Contract c WHERE c.book.id = :bookId AND c.status = 'ACTIVE' AND c.startDate <= :currentDate AND (c.endDate IS NULL OR c.endDate >= :currentDate)")
	List<Contract> findActiveContractsByBookId(@Param("bookId") Long bookId, @Param("currentDate") LocalDate currentDate);
}
