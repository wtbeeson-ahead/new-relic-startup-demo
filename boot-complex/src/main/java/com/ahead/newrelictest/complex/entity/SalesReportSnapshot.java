package com.ahead.newrelictest.complex.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class SalesReportSnapshot {

	public enum PeriodType {
		DAILY, WEEKLY, MONTHLY
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	private PeriodType periodType;

	private Instant periodStart;

	private Instant periodEnd;

	private BigDecimal totalRevenue;

	private long totalOrders;

	private Instant generatedAt = Instant.now();

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public PeriodType getPeriodType() {
		return periodType;
	}

	public void setPeriodType(PeriodType periodType) {
		this.periodType = periodType;
	}

	public Instant getPeriodStart() {
		return periodStart;
	}

	public void setPeriodStart(Instant periodStart) {
		this.periodStart = periodStart;
	}

	public Instant getPeriodEnd() {
		return periodEnd;
	}

	public void setPeriodEnd(Instant periodEnd) {
		this.periodEnd = periodEnd;
	}

	public BigDecimal getTotalRevenue() {
		return totalRevenue;
	}

	public void setTotalRevenue(BigDecimal totalRevenue) {
		this.totalRevenue = totalRevenue;
	}

	public long getTotalOrders() {
		return totalOrders;
	}

	public void setTotalOrders(long totalOrders) {
		this.totalOrders = totalOrders;
	}

	public Instant getGeneratedAt() {
		return generatedAt;
	}

	public void setGeneratedAt(Instant generatedAt) {
		this.generatedAt = generatedAt;
	}

}
