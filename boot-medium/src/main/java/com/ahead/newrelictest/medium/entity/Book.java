package com.ahead.newrelictest.medium.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Book {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String title;

	private int publicationYear;

	@ManyToOne
	@JsonIgnoreProperties("books")
	private Author author;

	@ManyToMany
	@JoinTable(
			name = "book_publisher",
			joinColumns = @JoinColumn(name = "book_id"),
			inverseJoinColumns = @JoinColumn(name = "publisher_id")
	)
	@JsonIgnoreProperties({"books", "contracts"})
	private List<Publisher> publishers = new ArrayList<>();

	@ManyToMany
	@JoinTable(
			name = "book_category",
			joinColumns = @JoinColumn(name = "book_id"),
			inverseJoinColumns = @JoinColumn(name = "category_id")
	)
	@JsonIgnoreProperties({"books", "parentCategory", "childCategories"})
	private List<Category> categories = new ArrayList<>();

	@ManyToMany
	@JoinTable(
			name = "book_tag",
			joinColumns = @JoinColumn(name = "book_id"),
			inverseJoinColumns = @JoinColumn(name = "tag_id")
	)
	@JsonIgnoreProperties({"books"})
	private List<Tag> tags = new ArrayList<>();

	@OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonIgnoreProperties({"book"})
	private List<BookEdition> editions = new ArrayList<>();

	@OneToOne(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonIgnoreProperties({"book"})
	private BookMetadata metadata;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public int getPublicationYear() {
		return publicationYear;
	}

	public void setPublicationYear(int publicationYear) {
		this.publicationYear = publicationYear;
	}

	public Author getAuthor() {
		return author;
	}

	public void setAuthor(Author author) {
		this.author = author;
	}

	public List<Publisher> getPublishers() {
		return publishers;
	}

	public void setPublishers(List<Publisher> publishers) {
		this.publishers = publishers;
	}

	public List<Category> getCategories() {
		return categories;
	}

	public void setCategories(List<Category> categories) {
		this.categories = categories;
	}

	public List<Tag> getTags() {
		return tags;
	}

	public void setTags(List<Tag> tags) {
		this.tags = tags;
	}

	public List<BookEdition> getEditions() {
		return editions;
	}

	public void setEditions(List<BookEdition> editions) {
		this.editions = editions;
	}

	public BookMetadata getMetadata() {
		return metadata;
	}

	public void setMetadata(BookMetadata metadata) {
		this.metadata = metadata;
	}

}
