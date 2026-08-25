package com.ahead.newrelictest.medium.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_transactions", indexes = {
		@Index(name = "idx_transaction_date", columnList = "transactionDate"),
		@Index(name = "idx_transaction_type", columnList = "type")
})
public class InventoryTransaction {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	private Inventory inventory;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private TransactionType type;

	@Column(name = "quantity_change", nullable = false)
	private Integer quantityChange;

	@Column(name = "quantity_before", nullable = false)
	private Integer quantityBefore;

	@Column(name = "quantity_after", nullable = false)
	private Integer quantityAfter;

	@Column(length = 500)
	private String reason;

	@Column(name = "reference_number", length = 100)
	private String referenceNumber;

	@Column(name = "transaction_date", nullable = false)
	private LocalDateTime transactionDate;

	@Column(name = "performed_by", length = 100)
	private String performedBy;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Inventory getInventory() {
		return inventory;
	}

	public void setInventory(Inventory inventory) {
		this.inventory = inventory;
	}

	public TransactionType getType() {
		return type;
	}

	public void setType(TransactionType type) {
		this.type = type;
	}

	public Integer getQuantityChange() {
		return quantityChange;
	}

	public void setQuantityChange(Integer quantityChange) {
		this.quantityChange = quantityChange;
	}

	public Integer getQuantityBefore() {
		return quantityBefore;
	}

	public void setQuantityBefore(Integer quantityBefore) {
		this.quantityBefore = quantityBefore;
	}

	public Integer getQuantityAfter() {
		return quantityAfter;
	}

	public void setQuantityAfter(Integer quantityAfter) {
		this.quantityAfter = quantityAfter;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public String getReferenceNumber() {
		return referenceNumber;
	}

	public void setReferenceNumber(String referenceNumber) {
		this.referenceNumber = referenceNumber;
	}

	public LocalDateTime getTransactionDate() {
		return transactionDate;
	}

	public void setTransactionDate(LocalDateTime transactionDate) {
		this.transactionDate = transactionDate;
	}

	public String getPerformedBy() {
		return performedBy;
	}

	public void setPerformedBy(String performedBy) {
		this.performedBy = performedBy;
	}
}
