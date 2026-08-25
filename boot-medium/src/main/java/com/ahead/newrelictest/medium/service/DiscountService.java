package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.DiscountRequest;
import com.ahead.newrelictest.medium.dto.DiscountResponse;
import com.ahead.newrelictest.medium.entity.Book;
import com.ahead.newrelictest.medium.entity.Discount;
import com.ahead.newrelictest.medium.entity.DiscountType;
import com.ahead.newrelictest.medium.exception.InvalidDiscountException;
import com.ahead.newrelictest.medium.repository.BookRepository;
import com.ahead.newrelictest.medium.repository.DiscountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DiscountService {

	private final DiscountRepository discountRepository;
	private final BookRepository bookRepository;

	public DiscountService(DiscountRepository discountRepository, BookRepository bookRepository) {
		this.discountRepository = discountRepository;
		this.bookRepository = bookRepository;
	}

	public List<DiscountResponse> findAll() {
		return discountRepository.findAll().stream()
				.map(DiscountResponse::from)
				.collect(Collectors.toList());
	}

	public DiscountResponse findById(Long id) {
		Discount discount = discountRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Discount not found: " + id));
		return DiscountResponse.from(discount);
	}

	public DiscountResponse findByCode(String code) {
		Discount discount = discountRepository.findByCodeAndActiveTrue(code)
				.orElseThrow(() -> new InvalidDiscountException("Discount code not found or inactive: " + code));
		return DiscountResponse.from(discount);
	}

	public List<DiscountResponse> findActiveDiscounts() {
		return discountRepository.findActiveDiscounts(LocalDateTime.now()).stream()
				.map(DiscountResponse::from)
				.collect(Collectors.toList());
	}

	@Transactional
	public DiscountResponse create(DiscountRequest request) {
		Discount discount = new Discount();
		discount.setCode(request.code());
		discount.setName(request.name());
		discount.setDiscountType(request.discountType());
		discount.setValue(request.value());
		discount.setMinPurchaseAmount(request.minPurchaseAmount());
		discount.setMaxDiscountAmount(request.maxDiscountAmount());
		discount.setValidFrom(request.validFrom());
		discount.setValidTo(request.validTo());
		discount.setUsageLimit(request.usageLimit());
		discount.setActive(request.active() != null ? request.active() : true);

		if (request.applicableBookIds() != null && !request.applicableBookIds().isEmpty()) {
			Set<Book> books = new HashSet<>();
			for (Long bookId : request.applicableBookIds()) {
				Book book = bookRepository.findById(bookId)
						.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));
				books.add(book);
			}
			discount.setApplicableBooks(books);
		}

		discount = discountRepository.save(discount);
		return DiscountResponse.from(discount);
	}

	@Transactional
	public DiscountResponse update(Long id, DiscountRequest request) {
		Discount discount = discountRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Discount not found: " + id));

		discount.setCode(request.code());
		discount.setName(request.name());
		discount.setDiscountType(request.discountType());
		discount.setValue(request.value());
		discount.setMinPurchaseAmount(request.minPurchaseAmount());
		discount.setMaxDiscountAmount(request.maxDiscountAmount());
		discount.setValidFrom(request.validFrom());
		discount.setValidTo(request.validTo());
		discount.setUsageLimit(request.usageLimit());
		if (request.active() != null) {
			discount.setActive(request.active());
		}

		if (request.applicableBookIds() != null) {
			Set<Book> books = new HashSet<>();
			for (Long bookId : request.applicableBookIds()) {
				Book book = bookRepository.findById(bookId)
						.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));
				books.add(book);
			}
			discount.setApplicableBooks(books);
		}

		discount = discountRepository.save(discount);
		return DiscountResponse.from(discount);
	}

	@Transactional
	public void delete(Long id) {
		Discount discount = discountRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Discount not found: " + id));
		discount.setActive(false);
		discountRepository.save(discount);
	}

	public void validateDiscount(String code, BigDecimal subtotal, Set<Long> bookIds) {
		Discount discount = discountRepository.findByCodeAndActiveTrue(code)
				.orElseThrow(() -> new InvalidDiscountException("Discount code not found or inactive: " + code));

		LocalDateTime now = LocalDateTime.now();
		if (discount.getValidFrom() != null && now.isBefore(discount.getValidFrom())) {
			throw new InvalidDiscountException("Discount code is not yet valid");
		}
		if (discount.getValidTo() != null && now.isAfter(discount.getValidTo())) {
			throw new InvalidDiscountException("Discount code has expired");
		}

		if (discount.getUsageLimit() != null && discount.getUsageCount() >= discount.getUsageLimit()) {
			throw new InvalidDiscountException("Discount code usage limit reached");
		}

		if (discount.getMinPurchaseAmount() != null && subtotal.compareTo(discount.getMinPurchaseAmount()) < 0) {
			throw new InvalidDiscountException(
					"Minimum purchase amount not met. Required: " + discount.getMinPurchaseAmount());
		}

		if (!discount.getApplicableBooks().isEmpty()) {
			boolean hasApplicableBook = bookIds.stream()
					.anyMatch(bookId -> discount.getApplicableBooks().stream()
							.anyMatch(book -> book.getId().equals(bookId)));
			if (!hasApplicableBook) {
				throw new InvalidDiscountException("Discount code is not applicable to any items in the order");
			}
		}
	}

	@Transactional
	public BigDecimal applyDiscount(String code, BigDecimal subtotal, Set<Long> bookIds) {
		validateDiscount(code, subtotal, bookIds);

		Discount discount = discountRepository.findByCodeAndActiveTrue(code)
				.orElseThrow(() -> new InvalidDiscountException("Discount code not found: " + code));

		discount.setUsageCount(discount.getUsageCount() + 1);
		discountRepository.save(discount);

		return calculateDiscountAmount(discount, subtotal);
	}

	public BigDecimal calculateDiscountAmount(Discount discount, BigDecimal subtotal) {
		BigDecimal discountAmount;

		if (discount.getDiscountType() == DiscountType.PERCENTAGE) {
			discountAmount = subtotal.multiply(discount.getValue())
					.divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
		} else {
			discountAmount = discount.getValue();
		}

		if (discount.getMaxDiscountAmount() != null &&
				discountAmount.compareTo(discount.getMaxDiscountAmount()) > 0) {
			discountAmount = discount.getMaxDiscountAmount();
		}

		if (discountAmount.compareTo(subtotal) > 0) {
			discountAmount = subtotal;
		}

		return discountAmount.setScale(2, RoundingMode.HALF_UP);
	}
}
