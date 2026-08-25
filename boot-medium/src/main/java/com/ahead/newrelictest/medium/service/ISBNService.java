package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.ISBNRequest;
import com.ahead.newrelictest.medium.dto.ISBNResponse;
import com.ahead.newrelictest.medium.entity.Book;
import com.ahead.newrelictest.medium.entity.ISBN;
import com.ahead.newrelictest.medium.entity.Publisher;
import com.ahead.newrelictest.medium.exception.DuplicateISBNException;
import com.ahead.newrelictest.medium.exception.InvalidISBNException;
import com.ahead.newrelictest.medium.exception.PublisherNotFoundException;
import com.ahead.newrelictest.medium.repository.BookRepository;
import com.ahead.newrelictest.medium.repository.ISBNRepository;
import com.ahead.newrelictest.medium.repository.PublisherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class ISBNService {

	private final ISBNRepository isbnRepository;
	private final BookRepository bookRepository;
	private final PublisherRepository publisherRepository;

	public ISBNService(ISBNRepository isbnRepository,
					   BookRepository bookRepository,
					   PublisherRepository publisherRepository) {
		this.isbnRepository = isbnRepository;
		this.bookRepository = bookRepository;
		this.publisherRepository = publisherRepository;
	}

	@Transactional
	public ISBNResponse register(ISBNRequest request) {
		if (!validateISBN(request.isbn())) {
			throw new InvalidISBNException("Invalid ISBN format: " + request.isbn());
		}

		if (isbnRepository.existsByIsbn(request.isbn())) {
			throw new DuplicateISBNException("ISBN already exists: " + request.isbn());
		}

		Book book = bookRepository.findById(request.bookId())
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + request.bookId()));

		Publisher publisher = publisherRepository.findById(request.publisherId())
				.orElseThrow(() -> new PublisherNotFoundException("Publisher not found: " + request.publisherId()));

		ISBN isbn = new ISBN();
		isbn.setIsbn(request.isbn());
		isbn.setBook(book);
		isbn.setPublisher(publisher);
		isbn.setFormat(request.format());
		isbn.setRegistrationDate(request.registrationDate() != null ? request.registrationDate() : LocalDate.now());
		isbn.setActive(true);
		isbn.setNotes(request.notes());

		ISBN saved = isbnRepository.save(isbn);
		return ISBNResponse.from(saved);
	}

	public ISBNResponse findByIsbn(String isbn) {
		ISBN isbnEntity = isbnRepository.findByIsbn(isbn)
				.orElseThrow(() -> new NoSuchElementException("ISBN not found: " + isbn));
		return ISBNResponse.from(isbnEntity);
	}

	public List<ISBNResponse> findByBook(Long bookId) {
		return isbnRepository.findByBookId(bookId).stream()
				.map(ISBNResponse::from)
				.collect(Collectors.toList());
	}

	public List<ISBNResponse> findByPublisher(Long publisherId) {
		return isbnRepository.findByPublisherId(publisherId).stream()
				.map(ISBNResponse::from)
				.collect(Collectors.toList());
	}

	@Transactional
	public void deactivate(Long id) {
		ISBN isbn = isbnRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("ISBN not found: " + id));
		isbn.setActive(false);
		isbnRepository.save(isbn);
	}

	public boolean validateISBN(String isbn) {
		if (isbn == null) {
			return false;
		}

		String cleanIsbn = isbn.replaceAll("[^0-9X]", "");

		if (cleanIsbn.length() == 10) {
			return validateISBN10(cleanIsbn);
		} else if (cleanIsbn.length() == 13) {
			return validateISBN13(cleanIsbn);
		}

		return false;
	}

	private boolean validateISBN10(String isbn) {
		int sum = 0;
		for (int i = 0; i < 9; i++) {
			int digit = Character.getNumericValue(isbn.charAt(i));
			sum += (10 - i) * digit;
		}

		char lastChar = isbn.charAt(9);
		int checkDigit = (lastChar == 'X') ? 10 : Character.getNumericValue(lastChar);
		sum += checkDigit;

		return (sum % 11 == 0);
	}

	private boolean validateISBN13(String isbn) {
		int sum = 0;
		for (int i = 0; i < 12; i++) {
			int digit = Character.getNumericValue(isbn.charAt(i));
			sum += (i % 2 == 0) ? digit : digit * 3;
		}

		int checkDigit = Character.getNumericValue(isbn.charAt(12));
		int calculatedCheck = (10 - (sum % 10)) % 10;

		return (checkDigit == calculatedCheck);
	}
}
