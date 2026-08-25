package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.BookEditionRequest;
import com.ahead.newrelictest.medium.dto.BookEditionResponse;
import com.ahead.newrelictest.medium.dto.UpdateBookEditionRequest;
import com.ahead.newrelictest.medium.entity.Book;
import com.ahead.newrelictest.medium.entity.BookEdition;
import com.ahead.newrelictest.medium.entity.EditionType;
import com.ahead.newrelictest.medium.entity.Series;
import com.ahead.newrelictest.medium.exception.BookEditionNotFoundException;
import com.ahead.newrelictest.medium.exception.DuplicateEditionException;
import com.ahead.newrelictest.medium.exception.SeriesNotFoundException;
import com.ahead.newrelictest.medium.repository.BookEditionRepository;
import com.ahead.newrelictest.medium.repository.BookRepository;
import com.ahead.newrelictest.medium.repository.SeriesRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class BookEditionService {

	private final BookEditionRepository bookEditionRepository;
	private final BookRepository bookRepository;
	private final SeriesRepository seriesRepository;

	public BookEditionService(BookEditionRepository bookEditionRepository, BookRepository bookRepository, SeriesRepository seriesRepository) {
		this.bookEditionRepository = bookEditionRepository;
		this.bookRepository = bookRepository;
		this.seriesRepository = seriesRepository;
	}

	@Transactional
	public BookEditionResponse createEdition(BookEditionRequest request) {
		Book book = bookRepository.findById(request.bookId())
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + request.bookId()));

		if (request.isbn13() != null && bookEditionRepository.findByIsbn13(request.isbn13()).isPresent()) {
			throw new DuplicateEditionException("Edition with ISBN-13 '" + request.isbn13() + "' already exists");
		}

		if (request.isbn10() != null && bookEditionRepository.findByIsbn10(request.isbn10()).isPresent()) {
			throw new DuplicateEditionException("Edition with ISBN-10 '" + request.isbn10() + "' already exists");
		}

		BookEdition edition = new BookEdition();
		edition.setBook(book);
		edition.setEditionType(request.editionType());
		edition.setIsbn13(request.isbn13());
		edition.setIsbn10(request.isbn10());
		edition.setFormat(request.format());
		edition.setPageCount(request.pageCount());
		edition.setLanguage(request.language());
		edition.setDimensions(request.dimensions());
		edition.setWeight(request.weight());
		edition.setPublishedDate(request.publishedDate());
		edition.setCoverImageUrl(request.coverImageUrl());
		edition.setVolumeNumber(request.volumeNumber());

		if (request.seriesId() != null) {
			Series series = seriesRepository.findById(request.seriesId())
					.orElseThrow(() -> new SeriesNotFoundException("Series not found: " + request.seriesId()));
			edition.setSeries(series);
		}

		return BookEditionResponse.from(bookEditionRepository.save(edition));
	}

	@Transactional
	public BookEditionResponse updateEdition(Long id, UpdateBookEditionRequest request) {
		BookEdition edition = bookEditionRepository.findById(id)
				.orElseThrow(() -> new BookEditionNotFoundException("Edition not found: " + id));

		if (request.editionType() != null) {
			edition.setEditionType(request.editionType());
		}

		if (request.isbn13() != null) {
			bookEditionRepository.findByIsbn13(request.isbn13()).ifPresent(existing -> {
				if (!existing.getId().equals(id)) {
					throw new DuplicateEditionException("Edition with ISBN-13 '" + request.isbn13() + "' already exists");
				}
			});
			edition.setIsbn13(request.isbn13());
		}

		if (request.isbn10() != null) {
			bookEditionRepository.findByIsbn10(request.isbn10()).ifPresent(existing -> {
				if (!existing.getId().equals(id)) {
					throw new DuplicateEditionException("Edition with ISBN-10 '" + request.isbn10() + "' already exists");
				}
			});
			edition.setIsbn10(request.isbn10());
		}

		if (request.format() != null) {
			edition.setFormat(request.format());
		}

		if (request.pageCount() != null) {
			edition.setPageCount(request.pageCount());
		}

		if (request.language() != null) {
			edition.setLanguage(request.language());
		}

		if (request.dimensions() != null) {
			edition.setDimensions(request.dimensions());
		}

		if (request.weight() != null) {
			edition.setWeight(request.weight());
		}

		if (request.publishedDate() != null) {
			edition.setPublishedDate(request.publishedDate());
		}

		if (request.coverImageUrl() != null) {
			edition.setCoverImageUrl(request.coverImageUrl());
		}

		if (request.volumeNumber() != null) {
			edition.setVolumeNumber(request.volumeNumber());
		}

		if (request.seriesId() != null) {
			Series series = seriesRepository.findById(request.seriesId())
					.orElseThrow(() -> new SeriesNotFoundException("Series not found: " + request.seriesId()));
			edition.setSeries(series);
		}

		return BookEditionResponse.from(bookEditionRepository.save(edition));
	}

	@Transactional
	public void deleteEdition(Long id) {
		BookEdition edition = bookEditionRepository.findById(id)
				.orElseThrow(() -> new BookEditionNotFoundException("Edition not found: " + id));
		bookEditionRepository.delete(edition);
	}

	public BookEditionResponse getEdition(Long id) {
		BookEdition edition = bookEditionRepository.findById(id)
				.orElseThrow(() -> new BookEditionNotFoundException("Edition not found: " + id));
		return BookEditionResponse.from(edition);
	}

	public List<BookEditionResponse> getEditionsByBook(Long bookId) {
		return bookEditionRepository.findByBookId(bookId).stream()
				.map(BookEditionResponse::from)
				.collect(Collectors.toList());
	}

	public BookEditionResponse getEditionByISBN(String isbn) {
		BookEdition edition = bookEditionRepository.findByIsbn13(isbn)
				.orElseGet(() -> bookEditionRepository.findByIsbn10(isbn)
						.orElseThrow(() -> new BookEditionNotFoundException("Edition not found with ISBN: " + isbn)));
		return BookEditionResponse.from(edition);
	}

	public List<BookEditionResponse> getEditionsByFormat(EditionType format) {
		return bookEditionRepository.findByEditionType(format).stream()
				.map(BookEditionResponse::from)
				.collect(Collectors.toList());
	}
}
