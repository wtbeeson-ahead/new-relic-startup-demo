package com.ahead.newrelictest.medium.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

@Entity
@Table(name = "inventory", uniqueConstraints = {
		@UniqueConstraint(columnNames = {"book_id", "warehouse_id"})
})
public class Inventory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	private Book book;

	@ManyToOne(optional = false)
	private Warehouse warehouse;

	@Column(name = "quantity_available", nullable = false)
	private Integer quantityAvailable = 0;

	@Column(name = "quantity_reserved", nullable = false)
	private Integer quantityReserved = 0;

	@Column(name = "reorder_point", nullable = false)
	private Integer reorderPoint = 10;

	@Column(name = "reorder_quantity", nullable = false)
	private Integer reorderQuantity = 50;

	@Column(name = "last_restocked")
	private LocalDateTime lastRestocked;

	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	@PreUpdate
	protected void onUpdate() {
		updatedAt = LocalDateTime.now();
	}

	public Integer getQuantityOnHand() {
		return quantityAvailable + quantityReserved;
	}

	public Boolean isLowStock() {
		return quantityAvailable <= reorderPoint;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Book getBook() {
		return book;
	}

	public void setBook(Book book) {
		this.book = book;
	}

	public Warehouse getWarehouse() {
		return warehouse;
	}

	public void setWarehouse(Warehouse warehouse) {
		this.warehouse = warehouse;
	}

	public Integer getQuantityAvailable() {
		return quantityAvailable;
	}

	public void setQuantityAvailable(Integer quantityAvailable) {
		this.quantityAvailable = quantityAvailable;
	}

	public Integer getQuantityReserved() {
		return quantityReserved;
	}

	public void setQuantityReserved(Integer quantityReserved) {
		this.quantityReserved = quantityReserved;
	}

	public Integer getReorderPoint() {
		return reorderPoint;
	}

	public void setReorderPoint(Integer reorderPoint) {
		this.reorderPoint = reorderPoint;
	}

	public Integer getReorderQuantity() {
		return reorderQuantity;
	}

	public void setReorderQuantity(Integer reorderQuantity) {
		this.reorderQuantity = reorderQuantity;
	}

	public LocalDateTime getLastRestocked() {
		return lastRestocked;
	}

	public void setLastRestocked(LocalDateTime lastRestocked) {
		this.lastRestocked = lastRestocked;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}
}
