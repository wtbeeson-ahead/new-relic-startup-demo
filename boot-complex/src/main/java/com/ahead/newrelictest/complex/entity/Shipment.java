package com.ahead.newrelictest.complex.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;

import java.time.Instant;

@Entity
public class Shipment {

	public enum Carrier {
		FEDEX, UPS
	}

	public enum Status {
		LABEL_CREATED, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, EXCEPTION
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne
	@JoinColumn(unique = true)
	@JsonIgnoreProperties("shipment")
	private Order order;

	@Enumerated(EnumType.STRING)
	private Carrier carrier;

	private String trackingNumber;

	@Enumerated(EnumType.STRING)
	private Status status = Status.LABEL_CREATED;

	private Instant estimatedDeliveryAt;

	private Instant shippedAt;

	private Instant deliveredAt;

	private Instant createdAt = Instant.now();

	private Instant updatedAt = Instant.now();

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Order getOrder() {
		return order;
	}

	public void setOrder(Order order) {
		this.order = order;
	}

	public Carrier getCarrier() {
		return carrier;
	}

	public void setCarrier(Carrier carrier) {
		this.carrier = carrier;
	}

	public String getTrackingNumber() {
		return trackingNumber;
	}

	public void setTrackingNumber(String trackingNumber) {
		this.trackingNumber = trackingNumber;
	}

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}

	public Instant getEstimatedDeliveryAt() {
		return estimatedDeliveryAt;
	}

	public void setEstimatedDeliveryAt(Instant estimatedDeliveryAt) {
		this.estimatedDeliveryAt = estimatedDeliveryAt;
	}

	public Instant getShippedAt() {
		return shippedAt;
	}

	public void setShippedAt(Instant shippedAt) {
		this.shippedAt = shippedAt;
	}

	public Instant getDeliveredAt() {
		return deliveredAt;
	}

	public void setDeliveredAt(Instant deliveredAt) {
		this.deliveredAt = deliveredAt;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Instant updatedAt) {
		this.updatedAt = updatedAt;
	}

}
