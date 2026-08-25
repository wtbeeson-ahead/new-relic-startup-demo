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
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "publication_schedule")
public class PublicationSchedule {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JsonIgnoreProperties({"publishers", "author"})
	private Book book;

	@ManyToOne
	@JsonIgnoreProperties({"contracts", "books"})
	private Publisher publisher;

	@Column(name = "planned_publication_date")
	private LocalDate plannedPublicationDate;

	@Column(name = "actual_publication_date")
	private LocalDate actualPublicationDate;

	private String format;

	@Column(name = "print_run")
	private Integer printRun;

	@Enumerated(EnumType.STRING)
	private TerritoryType territory;

	@Column(nullable = false)
	private String status;

	private String notes;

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

	public Publisher getPublisher() {
		return publisher;
	}

	public void setPublisher(Publisher publisher) {
		this.publisher = publisher;
	}

	public LocalDate getPlannedPublicationDate() {
		return plannedPublicationDate;
	}

	public void setPlannedPublicationDate(LocalDate plannedPublicationDate) {
		this.plannedPublicationDate = plannedPublicationDate;
	}

	public LocalDate getActualPublicationDate() {
		return actualPublicationDate;
	}

	public void setActualPublicationDate(LocalDate actualPublicationDate) {
		this.actualPublicationDate = actualPublicationDate;
	}

	public String getFormat() {
		return format;
	}

	public void setFormat(String format) {
		this.format = format;
	}

	public Integer getPrintRun() {
		return printRun;
	}

	public void setPrintRun(Integer printRun) {
		this.printRun = printRun;
	}

	public TerritoryType getTerritory() {
		return territory;
	}

	public void setTerritory(TerritoryType territory) {
		this.territory = territory;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}
}
