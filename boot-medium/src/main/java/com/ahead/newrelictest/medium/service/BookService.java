package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.BookRequest;
import com.ahead.newrelictest.medium.dto.BookSearchRequest;
import com.ahead.newrelictest.medium.dto.BookSearchResponse;
import com.ahead.newrelictest.medium.dto.CategorySummaryResponse;
import com.ahead.newrelictest.medium.dto.PublisherSummaryResponse;
import com.ahead.newrelictest.medium.dto.TagResponse;
import com.ahead.newrelictest.medium.entity.Author;
import com.ahead.newrelictest.medium.entity.Book;
import com.ahead.newrelictest.medium.entity.Category;
import com.ahead.newrelictest.medium.entity.Publisher;
import com.ahead.newrelictest.medium.entity.Tag;
import com.ahead.newrelictest.medium.exception.CategoryNotFoundException;
import com.ahead.newrelictest.medium.exception.PublisherNotFoundException;
import com.ahead.newrelictest.medium.exception.TagNotFoundException;
import com.ahead.newrelictest.medium.repository.AuthorRepository;
import com.ahead.newrelictest.medium.repository.BookRepository;
import com.ahead.newrelictest.medium.repository.CategoryRepository;
import com.ahead.newrelictest.medium.repository.PublisherRepository;
import com.ahead.newrelictest.medium.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class BookService {

	private final BookRepository bookRepository;
	private final AuthorRepository authorRepository;
	private final PublisherRepository publisherRepository;
	private final CategoryRepository categoryRepository;
	private final TagRepository tagRepository;

	public BookService(BookRepository bookRepository, AuthorRepository authorRepository, PublisherRepository publisherRepository, CategoryRepository categoryRepository, TagRepository tagRepository) {
		this.bookRepository = bookRepository;
		this.authorRepository = authorRepository;
		this.publisherRepository = publisherRepository;
		this.categoryRepository = categoryRepository;
		this.tagRepository = tagRepository;
	}

	public List<Book> findAll() {
		return bookRepository.findAll();
	}

	public Book findById(Long id) {
		return bookRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + id));
	}

	public Book create(BookRequest request) {
		Author author = authorRepository.findById(request.authorId())
				.orElseThrow(() -> new NoSuchElementException("Author not found: " + request.authorId()));

		Book book = new Book();
		book.setTitle(request.title());
		book.setPublicationYear(request.publicationYear());
		book.setAuthor(author);
		return bookRepository.save(book);
	}

	public void delete(Long id) {
		bookRepository.deleteById(id);
	}

	@Transactional
	public void addPublisher(Long bookId, Long publisherId) {
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));

		Publisher publisher = publisherRepository.findById(publisherId)
				.orElseThrow(() -> new PublisherNotFoundException("Publisher not found: " + publisherId));

		if (!book.getPublishers().contains(publisher)) {
			book.getPublishers().add(publisher);
			bookRepository.save(book);
		}
	}

	@Transactional
	public void removePublisher(Long bookId, Long publisherId) {
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));

		Publisher publisher = publisherRepository.findById(publisherId)
				.orElseThrow(() -> new PublisherNotFoundException("Publisher not found: " + publisherId));

		book.getPublishers().remove(publisher);
		bookRepository.save(book);
	}

	public List<PublisherSummaryResponse> getPublishers(Long bookId) {
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));

		return book.getPublishers().stream()
				.map(PublisherSummaryResponse::from)
				.collect(Collectors.toList());
	}

	@Transactional
	public void addCategory(Long bookId, Long categoryId) {
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));

		Category category = categoryRepository.findById(categoryId)
				.orElseThrow(() -> new CategoryNotFoundException("Category not found: " + categoryId));

		if (!book.getCategories().contains(category)) {
			book.getCategories().add(category);
			bookRepository.save(book);
		}
	}

	@Transactional
	public void removeCategory(Long bookId, Long categoryId) {
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));

		Category category = categoryRepository.findById(categoryId)
				.orElseThrow(() -> new CategoryNotFoundException("Category not found: " + categoryId));

		book.getCategories().remove(category);
		bookRepository.save(book);
	}

	public List<CategorySummaryResponse> getCategories(Long bookId) {
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));

		return book.getCategories().stream()
				.map(CategorySummaryResponse::from)
				.collect(Collectors.toList());
	}

	@Transactional
	public void addTag(Long bookId, Long tagId) {
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));

		Tag tag = tagRepository.findById(tagId)
				.orElseThrow(() -> new TagNotFoundException("Tag not found: " + tagId));

		if (!book.getTags().contains(tag)) {
			book.getTags().add(tag);
			tag.setUsageCount(tag.getUsageCount() + 1);
			tagRepository.save(tag);
			bookRepository.save(book);
		}
	}

	@Transactional
	public void removeTag(Long bookId, Long tagId) {
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));

		Tag tag = tagRepository.findById(tagId)
				.orElseThrow(() -> new TagNotFoundException("Tag not found: " + tagId));

		if (book.getTags().remove(tag)) {
			tag.setUsageCount(Math.max(0, tag.getUsageCount() - 1));
			tagRepository.save(tag);
			bookRepository.save(book);
		}
	}

	public List<TagResponse> getTags(Long bookId) {
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));

		return book.getTags().stream()
				.map(TagResponse::from)
				.collect(Collectors.toList());
	}

	public List<BookSearchResponse> searchBooks(BookSearchRequest request) {
		List<Book> books = bookRepository.findAll();

		if (request.title() != null && !request.title().isEmpty()) {
			books = books.stream()
					.filter(book -> book.getTitle().toLowerCase().contains(request.title().toLowerCase()))
					.collect(Collectors.toList());
		}

		if (request.authorName() != null && !request.authorName().isEmpty()) {
			books = books.stream()
					.filter(book -> book.getAuthor() != null && 
							book.getAuthor().getName().toLowerCase().contains(request.authorName().toLowerCase()))
					.collect(Collectors.toList());
		}

		if (request.categoryIds() != null && !request.categoryIds().isEmpty()) {
			books = books.stream()
					.filter(book -> book.getCategories().stream()
							.anyMatch(cat -> request.categoryIds().contains(cat.getId())))
					.collect(Collectors.toList());
		}

		if (request.tagIds() != null && !request.tagIds().isEmpty()) {
			books = books.stream()
					.filter(book -> book.getTags().stream()
							.anyMatch(tag -> request.tagIds().contains(tag.getId())))
					.collect(Collectors.toList());
		}

		if (request.seriesId() != null) {
			books = books.stream()
					.filter(book -> book.getEditions().stream()
							.anyMatch(edition -> edition.getSeries() != null && 
									edition.getSeries().getId().equals(request.seriesId())))
					.collect(Collectors.toList());
		}

		if (request.editionType() != null) {
			books = books.stream()
					.filter(book -> book.getEditions().stream()
							.anyMatch(edition -> edition.getEditionType() == request.editionType()))
					.collect(Collectors.toList());
		}

		if (request.language() != null) {
			books = books.stream()
					.filter(book -> book.getEditions().stream()
							.anyMatch(edition -> edition.getLanguage() == request.language()))
					.collect(Collectors.toList());
		}

		if (request.targetAudience() != null) {
			books = books.stream()
					.filter(book -> book.getMetadata() != null && 
							book.getMetadata().getTargetAudience() == request.targetAudience())
					.collect(Collectors.toList());
		}

		if (request.minPublicationYear() != null) {
			books = books.stream()
					.filter(book -> book.getPublicationYear() >= request.minPublicationYear())
					.collect(Collectors.toList());
		}

		if (request.maxPublicationYear() != null) {
			books = books.stream()
					.filter(book -> book.getPublicationYear() <= request.maxPublicationYear())
					.collect(Collectors.toList());
		}

		return books.stream()
				.map(BookSearchResponse::from)
				.collect(Collectors.toList());
	}

}
