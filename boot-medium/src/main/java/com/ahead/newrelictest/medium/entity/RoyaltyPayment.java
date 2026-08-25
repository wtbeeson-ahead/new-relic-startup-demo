package com.ahead.newrelictest.medium.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "royalty_payment")
public class RoyaltyPayment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "payment_id", nullable = false, unique = true)
	private String paymentId;

	@ManyToOne
	@JsonIgnoreProperties({"contractRights", "royaltyPayments"})
	private Contract contract;

	@Column(name = "payment_date", nullable = false)
	private LocalDate paymentDate;

	@Column(name = "period_start", nullable = false)
	private LocalDate periodStart;

	@Column(name = "period_end", nullable = false)
	private LocalDate periodEnd;

	@Column(name = "units_sold", nullable = false)
	private Integer unitsSold;

	@Column(name = "gross_revenue", precision = 10, scale = 2)
	private BigDecimal grossRevenue;

	@Column(name = "royalty_rate", precision = 5, scale = 2)
	private BigDecimal royaltyRate;

	@Column(name = "royalty_amount", precision = 10, scale = 2)
	private BigDecimal royaltyAmount;

	@Column(name = "advance_deduction", precision = 10, scale = 2)
	private BigDecimal advanceDeduction;

	@Column(name = "net_payment", precision = 10, scale = 2)
	private BigDecimal netPayment;

	@Enumerated(EnumType.STRING)
	private Currency currency;

	private String notes;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@PrePersist
	protected void onCreate() {
		if (paymentId == null) {
			paymentId = UUID.randomUUID().toString();
		}
		if (advanceDeduction == null) {
			advanceDeduction = BigDecimal.ZERO;
		}
		createdAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getPaymentId() {
		return paymentId;
	}

	public void setPaymentId(String paymentId) {
		this.paymentId = paymentId;
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	public LocalDate getPaymentDate() {
		return paymentDate;
	}

	public void setPaymentDate(LocalDate paymentDate) {
		this.paymentDate = paymentDate;
	}

	public LocalDate getPeriodStart() {
		return periodStart;
	}

	public void setPeriodStart(LocalDate periodStart) {
		this.periodStart = periodStart;
	}

	public LocalDate getPeriodEnd() {
		return periodEnd;
	}

	public void setPeriodEnd(LocalDate periodEnd) {
		this.periodEnd = periodEnd;
	}

	public Integer getUnitsSold() {
		return unitsSold;
	}

	public void setUnitsSold(Integer unitsSold) {
		this.unitsSold = unitsSold;
	}

	public BigDecimal getGrossRevenue() {
		return grossRevenue;
	}

	public void setGrossRevenue(BigDecimal grossRevenue) {
		this.grossRevenue = grossRevenue;
	}

	public BigDecimal getRoyaltyRate() {
		return royaltyRate;
	}

	public void setRoyaltyRate(BigDecimal royaltyRate) {
		this.royaltyRate = royaltyRate;
	}

	public BigDecimal getRoyaltyAmount() {
		return royaltyAmount;
	}

	public void setRoyaltyAmount(BigDecimal royaltyAmount) {
		this.royaltyAmount = royaltyAmount;
	}

	public BigDecimal getAdvanceDeduction() {
		return advanceDeduction;
	}

	public void setAdvanceDeduction(BigDecimal advanceDeduction) {
		this.advanceDeduction = advanceDeduction;
	}

	public BigDecimal getNetPayment() {
		return netPayment;
	}

	public void setNetPayment(BigDecimal netPayment) {
		this.netPayment = netPayment;
	}

	public Currency getCurrency() {
		return currency;
	}

	public void setCurrency(Currency currency) {
		this.currency = currency;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
}
