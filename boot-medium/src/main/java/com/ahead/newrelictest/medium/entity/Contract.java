package com.ahead.newrelictest.medium.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "contract")
public class Contract {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "contract_id", nullable = false, unique = true)
	private String contractId;

	@ManyToOne
	@JsonIgnoreProperties({"contracts", "books"})
	private Publisher publisher;

	@ManyToOne
	@JsonIgnoreProperties({"publishers", "author"})
	private Book book;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ContractStatus status;

	@Column(name = "start_date", nullable = false)
	private LocalDate startDate;

	@Column(name = "end_date")
	private LocalDate endDate;

	@Column(name = "royalty_percentage", precision = 5, scale = 2)
	private BigDecimal royaltyPercentage;

	@Column(name = "advance_amount", precision = 10, scale = 2)
	private BigDecimal advanceAmount;

	@Column(name = "advance_paid", precision = 10, scale = 2)
	private BigDecimal advancePaid;

	@Column(name = "minimum_print_run")
	private Integer minimumPrintRun;

	@Enumerated(EnumType.STRING)
	private TerritoryType territory;

	@Column(name = "specific_territories")
	private String specificTerritories;

	@Column(name = "exclusive_rights")
	private Boolean exclusiveRights;

	@Column(name = "auto_renewal")
	private Boolean autoRenewal;

	@Column(length = 2000)
	private String notes;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ContractRights> contractRights = new ArrayList<>();

	@OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<RoyaltyPayment> royaltyPayments = new ArrayList<>();

	@PrePersist
	protected void onCreate() {
		if (contractId == null) {
			contractId = UUID.randomUUID().toString();
		}
		if (status == null) {
			status = ContractStatus.DRAFT;
		}
		if (advancePaid == null) {
			advancePaid = BigDecimal.ZERO;
		}
		if (exclusiveRights == null) {
			exclusiveRights = false;
		}
		if (autoRenewal == null) {
			autoRenewal = false;
		}
		createdAt = LocalDateTime.now();
		updatedAt = LocalDateTime.now();
	}

	@PreUpdate
	protected void onUpdate() {
		updatedAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getContractId() {
		return contractId;
	}

	public void setContractId(String contractId) {
		this.contractId = contractId;
	}

	public Publisher getPublisher() {
		return publisher;
	}

	public void setPublisher(Publisher publisher) {
		this.publisher = publisher;
	}

	public Book getBook() {
		return book;
	}

	public void setBook(Book book) {
		this.book = book;
	}

	public ContractStatus getStatus() {
		return status;
	}

	public void setStatus(ContractStatus status) {
		this.status = status;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	public BigDecimal getRoyaltyPercentage() {
		return royaltyPercentage;
	}

	public void setRoyaltyPercentage(BigDecimal royaltyPercentage) {
		this.royaltyPercentage = royaltyPercentage;
	}

	public BigDecimal getAdvanceAmount() {
		return advanceAmount;
	}

	public void setAdvanceAmount(BigDecimal advanceAmount) {
		this.advanceAmount = advanceAmount;
	}

	public BigDecimal getAdvancePaid() {
		return advancePaid;
	}

	public void setAdvancePaid(BigDecimal advancePaid) {
		this.advancePaid = advancePaid;
	}

	public Integer getMinimumPrintRun() {
		return minimumPrintRun;
	}

	public void setMinimumPrintRun(Integer minimumPrintRun) {
		this.minimumPrintRun = minimumPrintRun;
	}

	public TerritoryType getTerritory() {
		return territory;
	}

	public void setTerritory(TerritoryType territory) {
		this.territory = territory;
	}

	public String getSpecificTerritories() {
		return specificTerritories;
	}

	public void setSpecificTerritories(String specificTerritories) {
		this.specificTerritories = specificTerritories;
	}

	public Boolean getExclusiveRights() {
		return exclusiveRights;
	}

	public void setExclusiveRights(Boolean exclusiveRights) {
		this.exclusiveRights = exclusiveRights;
	}

	public Boolean getAutoRenewal() {
		return autoRenewal;
	}

	public void setAutoRenewal(Boolean autoRenewal) {
		this.autoRenewal = autoRenewal;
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

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	public List<ContractRights> getContractRights() {
		return contractRights;
	}

	public void setContractRights(List<ContractRights> contractRights) {
		this.contractRights = contractRights;
	}

	public List<RoyaltyPayment> getRoyaltyPayments() {
		return royaltyPayments;
	}

	public void setRoyaltyPayments(List<RoyaltyPayment> royaltyPayments) {
		this.royaltyPayments = royaltyPayments;
	}
}
