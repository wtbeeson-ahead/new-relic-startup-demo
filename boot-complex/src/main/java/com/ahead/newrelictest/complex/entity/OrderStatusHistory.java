package com.ahead.newrelictest.complex.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.time.Instant;

@Entity
public class OrderStatusHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JsonIgnoreProperties("statusHistory")
	private Order order;

	@Enumerated(EnumType.STRING)
	private Order.Status fromStatus;

	@Enumerated(EnumType.STRING)
	private Order.Status toStatus;

	private String note;

	private Instant changedAt = Instant.now();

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

	public Order.Status getFromStatus() {
		return fromStatus;
	}

	public void setFromStatus(Order.Status fromStatus) {
		this.fromStatus = fromStatus;
	}

	public Order.Status getToStatus() {
		return toStatus;
	}

	public void setToStatus(Order.Status toStatus) {
		this.toStatus = toStatus;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public Instant getChangedAt() {
		return changedAt;
	}

	public void setChangedAt(Instant changedAt) {
		this.changedAt = changedAt;
	}

}
