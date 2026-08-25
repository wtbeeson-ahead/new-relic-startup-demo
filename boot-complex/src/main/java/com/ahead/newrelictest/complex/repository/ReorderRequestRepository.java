package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.ReorderRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReorderRequestRepository extends JpaRepository<ReorderRequest, Long> {

	List<ReorderRequest> findByStatus(ReorderRequest.Status status);

	Optional<ReorderRequest> findFirstByProductIdAndStatusIn(Long productId, List<ReorderRequest.Status> statuses);

}
