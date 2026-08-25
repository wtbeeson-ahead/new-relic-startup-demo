package com.ahead.newrelictest.complex.job;

import com.ahead.newrelictest.complex.entity.Shipment;
import com.ahead.newrelictest.complex.repository.ShipmentRepository;
import com.ahead.newrelictest.complex.service.ShipmentService;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class ShipmentTrackingJob implements Job {

	private static final Logger log = LoggerFactory.getLogger(ShipmentTrackingJob.class);

	@Autowired
	private ShipmentRepository shipmentRepository;

	@Autowired
	private ShipmentService shipmentService;

	@Value("${app.shipping.transit-threshold-minutes:2}")
	private long transitThresholdMinutes;

	@Value("${app.shipping.delivery-threshold-minutes:2}")
	private long deliveryThresholdMinutes;

	@Override
	public void execute(JobExecutionContext context) {
		advance(List.of(Shipment.Status.IN_TRANSIT), transitThresholdMinutes);
		advance(List.of(Shipment.Status.OUT_FOR_DELIVERY), deliveryThresholdMinutes);
	}

	private void advance(List<Shipment.Status> statuses, long thresholdMinutes) {
		Instant threshold = Instant.now().minus(thresholdMinutes, ChronoUnit.MINUTES);
		List<Shipment> shipments = shipmentRepository.findByStatusInAndUpdatedAtBefore(statuses, threshold);

		for (Shipment shipment : shipments) {
			shipmentService.advance(shipment);
			log.info("Shipment {} for order {} advanced from {}", shipment.getTrackingNumber(),
					shipment.getOrder().getId(), statuses);
		}
	}

}
