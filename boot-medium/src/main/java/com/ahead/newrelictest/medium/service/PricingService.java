package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.BookPriceRequest;
import com.ahead.newrelictest.medium.dto.BookPriceResponse;
import com.ahead.newrelictest.medium.entity.Book;
import com.ahead.newrelictest.medium.entity.BookPrice;
import com.ahead.newrelictest.medium.entity.PriceType;
import com.ahead.newrelictest.medium.exception.InvalidPriceException;
import com.ahead.newrelictest.medium.repository.BookPriceRepository;
import com.ahead.newrelictest.medium.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class PricingService {

	private final BookPriceRepository bookPriceRepository;
	private final BookRepository bookRepository;

	public PricingService(BookPriceRepository bookPriceRepository, BookRepository bookRepository) {
		this.bookPriceRepository = bookPriceRepository;
		this.bookRepository = bookRepository;
	}

	public List<BookPriceResponse> findAll() {
		return bookPriceRepository.findAll().stream()
				.map(BookPriceResponse::from)
				.collect(Collectors.toList());
	}

	public BookPriceResponse findById(Long id) {
		BookPrice bookPrice = bookPriceRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Book price not found: " + id));
		return BookPriceResponse.from(bookPrice);
	}

	public List<BookPriceResponse> findByBookId(Long bookId) {
		return bookPriceRepository.findByBookIdAndActiveTrue(bookId).stream()
				.map(BookPriceResponse::from)
				.collect(Collectors.toList());
	}

	public BookPriceResponse findByBookIdAndPriceType(Long bookId, PriceType priceType) {
		BookPrice bookPrice = bookPriceRepository.findByBookIdAndPriceTypeAndActiveTrue(bookId, priceType)
				.orElseThrow(() -> new InvalidPriceException(
						"No active price found for book " + bookId + " with type " + priceType));
		return BookPriceResponse.from(bookPrice);
	}

	public BookPriceResponse getEffectivePrice(Long bookId, PriceType priceType, LocalDate date) {
		BookPrice bookPrice = bookPriceRepository.findCurrentPriceByBookIdAndPriceType(bookId, priceType, date)
				.orElseThrow(() -> new InvalidPriceException(
						"No effective price found for book " + bookId + " with type " + priceType + " on " + date));
		return BookPriceResponse.from(bookPrice);
	}

	public BookPriceResponse getCurrentPrice(Long bookId, PriceType priceType) {
		return getEffectivePrice(bookId, priceType, LocalDate.now());
	}

	@Transactional
	public BookPriceResponse create(BookPriceRequest request) {
		Book book = bookRepository.findById(request.bookId())
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + request.bookId()));

		BookPrice bookPrice = new BookPrice();
		bookPrice.setBook(book);
		bookPrice.setPriceType(request.priceType());
		bookPrice.setAmount(request.amount());
		bookPrice.setCurrency(request.currency());
		bookPrice.setEffectiveFrom(request.effectiveFrom());
		bookPrice.setEffectiveTo(request.effectiveTo());
		bookPrice.setActive(request.active() != null ? request.active() : true);

		bookPrice = bookPriceRepository.save(bookPrice);
		return BookPriceResponse.from(bookPrice);
	}

	@Transactional
	public BookPriceResponse update(Long id, BookPriceRequest request) {
		BookPrice bookPrice = bookPriceRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Book price not found: " + id));

		bookPrice.setAmount(request.amount());
		bookPrice.setCurrency(request.currency());
		bookPrice.setEffectiveFrom(request.effectiveFrom());
		bookPrice.setEffectiveTo(request.effectiveTo());
		if (request.active() != null) {
			bookPrice.setActive(request.active());
		}

		bookPrice = bookPriceRepository.save(bookPrice);
		return BookPriceResponse.from(bookPrice);
	}

	@Transactional
	public void delete(Long id) {
		BookPrice bookPrice = bookPriceRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Book price not found: " + id));
		bookPrice.setActive(false);
		bookPriceRepository.save(bookPrice);
	}
}
