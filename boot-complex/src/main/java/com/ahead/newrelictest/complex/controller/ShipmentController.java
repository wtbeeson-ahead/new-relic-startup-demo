package com.ahead.newrelictest.complex.controller;

import com.ahead.newrelictest.complex.entity.Shipment;
import com.ahead.newrelictest.complex.service.ShipmentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders/{orderId}/shipment")
public class ShipmentController {

	private final ShipmentService shipmentService;

	public ShipmentController(ShipmentService shipmentService) {
		this.shipmentService = shipmentService;
	}

	@GetMapping
	public Shipment getShipment(@PathVariable Long orderId) {
		return shipmentService.findByOrder(orderId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Shipment createShipment(@PathVariable Long orderId) {
		return shipmentService.createShipment(orderId);
	}

}
