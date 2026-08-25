package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.ReturnRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, Long> {

	List<ReturnRequest> findByOrderId(Long orderId);

	List<ReturnRequest> findByStatus(ReturnRequest.Status status);

}
