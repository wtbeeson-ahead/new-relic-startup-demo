package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.entity.Order;
import com.ahead.newrelictest.complex.entity.Shipment;
import com.ahead.newrelictest.complex.repository.OrderRepository;
import com.ahead.newrelictest.complex.repository.ShipmentRepository;
import com.ahead.newrelictest.complex.shipping.CarrierLabelResult;
import com.ahead.newrelictest.complex.shipping.ShippingCarrierClient;
import com.ahead.newrelictest.complex.ws.OrderEventBroadcaster;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ShipmentService {

	private final ShipmentRepository shipmentRepository;
	private final OrderRepository orderRepository;
	private final ShippingCarrierClient shippingCarrierClient;
	private final OrderStatusService orderStatusService;
	private final OrderEventBroadcaster orderEventBroadcaster;
	private final EmailNotificationService emailNotificationService;

	@Value("${app.shipping.exception-rate:0.05}")
	private double exceptionRate;

	public ShipmentService(ShipmentRepository shipmentRepository,
			OrderRepository orderRepository,
			ShippingCarrierClient shippingCarrierClient,
			OrderStatusService orderStatusService,
			OrderEventBroadcaster orderEventBroadcaster,
			EmailNotificationService emailNotificationService) {
		this.shipmentRepository = shipmentRepository;
		this.orderRepository = orderRepository;
		this.shippingCarrierClient = shippingCarrierClient;
		this.orderStatusService = orderStatusService;
		this.orderEventBroadcaster = orderEventBroadcaster;
		this.emailNotificationService = emailNotificationService;
	}

	public Shipment findByOrder(Long orderId) {
		return shipmentRepository.findByOrderId(orderId)
				.orElseThrow(() -> new NoSuchElementException("Shipment not found for order: " + orderId));
	}

	public Shipment createShipment(Long orderId) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new NoSuchElementException("Order not found: " + orderId));

		if (order.getStatus() != Order.Status.CONFIRMED) {
			throw new IllegalStateException("Cannot create shipment for order in status: " + order.getStatus());
		}
		if (shipmentRepository.findByOrderId(orderId).isPresent()) {
			throw new IllegalStateException("Shipment already exists for order: " + orderId);
		}

		CarrierLabelResult label = shippingCarrierClient.createLabel(order);

		Shipment shipment = new Shipment();
		shipment.setOrder(order);
		shipment.setCarrier(label.carrier());
		shipment.setTrackingNumber(label.trackingNumber());
		shipment.setEstimatedDeliveryAt(label.estimatedDeliveryAt());
		shipment.setStatus(Shipment.Status.IN_TRANSIT);
		shipment.setShippedAt(Instant.now());
		Shipment saved = shipmentRepository.save(shipment);

		orderStatusService.transition(order, Order.Status.SHIPPED,
				"Shipment created via " + label.carrier() + ", tracking " + label.trackingNumber());
		emailNotificationService.sendShippingUpdate(saved);

		return saved;
	}

	public void advance(Shipment shipment) {
		if (ThreadLocalRandom.current().nextDouble() < exceptionRate) {
			shipment.setStatus(Shipment.Status.EXCEPTION);
			shipment.setUpdatedAt(Instant.now());
			shipmentRepository.save(shipment);
			orderEventBroadcaster.broadcast("Shipment " + shipment.getTrackingNumber() + " for order #"
					+ shipment.getOrder().getId() + " encountered a carrier exception");
			return;
		}

		switch (shipment.getStatus()) {
			case IN_TRANSIT -> {
				shipment.setStatus(Shipment.Status.OUT_FOR_DELIVERY);
				shipment.setUpdatedAt(Instant.now());
				shipmentRepository.save(shipment);
				orderEventBroadcaster.broadcast("Shipment " + shipment.getTrackingNumber() + " for order #"
						+ shipment.getOrder().getId() + " is out for delivery");
			}
			case OUT_FOR_DELIVERY -> {
				shipment.setStatus(Shipment.Status.DELIVERED);
				shipment.setDeliveredAt(Instant.now());
				shipment.setUpdatedAt(Instant.now());
				shipmentRepository.save(shipment);
				orderStatusService.transition(shipment.getOrder(), Order.Status.DELIVERED, "Package delivered");
				emailNotificationService.sendDeliveryUpdate(shipment);
			}
			default -> {
				// LABEL_CREATED, DELIVERED, EXCEPTION are not advanced by the tracking job
			}
		}
	}

}
