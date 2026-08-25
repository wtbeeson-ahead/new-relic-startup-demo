package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

	Optional<Shipment> findByOrderId(Long orderId);

	List<Shipment> findByStatusInAndUpdatedAtBefore(List<Shipment.Status> statuses, Instant threshold);

}
