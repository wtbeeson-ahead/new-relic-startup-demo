package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.BookRatingsSummary;
import com.ahead.newrelictest.medium.dto.BookReviewRequest;
import com.ahead.newrelictest.medium.dto.BookReviewResponse;
import com.ahead.newrelictest.medium.dto.UpdateReviewRequest;
import com.ahead.newrelictest.medium.entity.Book;
import com.ahead.newrelictest.medium.entity.BookReview;
import com.ahead.newrelictest.medium.entity.Customer;
import com.ahead.newrelictest.medium.exception.CustomerNotFoundException;
import com.ahead.newrelictest.medium.repository.BookRepository;
import com.ahead.newrelictest.medium.repository.BookReviewRepository;
import com.ahead.newrelictest.medium.repository.CustomerRepository;
import com.ahead.newrelictest.medium.repository.SalesTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class BookReviewService {

	private final BookReviewRepository bookReviewRepository;
	private final CustomerRepository customerRepository;
	private final BookRepository bookRepository;
	private final SalesTransactionRepository salesTransactionRepository;

	public BookReviewService(BookReviewRepository bookReviewRepository,
							 CustomerRepository customerRepository,
							 BookRepository bookRepository,
							 SalesTransactionRepository salesTransactionRepository) {
		this.bookReviewRepository = bookReviewRepository;
		this.customerRepository = customerRepository;
		this.bookRepository = bookRepository;
		this.salesTransactionRepository = salesTransactionRepository;
	}

	public List<BookReviewResponse> findByBookId(Long bookId) {
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));

		return bookReviewRepository.findByBookIdOrderByReviewDateDesc(bookId).stream()
				.map(BookReviewResponse::from)
				.collect(Collectors.toList());
	}

	public List<BookReviewResponse> findByCustomerId(Long customerId) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		return bookReviewRepository.findByCustomerId(customerId).stream()
				.map(BookReviewResponse::from)
				.collect(Collectors.toList());
	}

	public BookReviewResponse findById(Long id) {
		BookReview review = bookReviewRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Review not found: " + id));
		return BookReviewResponse.from(review);
	}

	@Transactional
	public BookReviewResponse create(Long customerId, BookReviewRequest request) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		Book book = bookRepository.findById(request.bookId())
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + request.bookId()));

		if (bookReviewRepository.existsByBookIdAndCustomerId(request.bookId(), customerId)) {
			throw new IllegalArgumentException("Customer has already reviewed this book");
		}

		BookReview review = new BookReview();
		review.setCustomer(customer);
		review.setBook(book);
		review.setRating(request.rating());
		review.setTitle(request.title());
		review.setReviewText(request.reviewText());

		boolean hasPurchased = verifyPurchase(customerId, request.bookId());
		review.setVerified(hasPurchased);

		review = bookReviewRepository.save(review);
		return BookReviewResponse.from(review);
	}

	@Transactional
	public BookReviewResponse update(Long id, Long customerId, UpdateReviewRequest request) {
		BookReview review = bookReviewRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Review not found: " + id));

		if (!review.getCustomer().getId().equals(customerId)) {
			throw new IllegalArgumentException("Customer can only update their own reviews");
		}

		if (request.rating() != null) {
			review.setRating(request.rating());
		}
		if (request.title() != null) {
			review.setTitle(request.title());
		}
		if (request.reviewText() != null) {
			review.setReviewText(request.reviewText());
		}

		review = bookReviewRepository.save(review);
		return BookReviewResponse.from(review);
	}

	@Transactional
	public void delete(Long id, Long customerId) {
		BookReview review = bookReviewRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Review not found: " + id));

		if (!review.getCustomer().getId().equals(customerId)) {
			throw new IllegalArgumentException("Customer can only delete their own reviews");
		}

		bookReviewRepository.delete(review);
	}

	@Transactional
	public BookReviewResponse markAsHelpful(Long reviewId) {
		BookReview review = bookReviewRepository.findById(reviewId)
				.orElseThrow(() -> new NoSuchElementException("Review not found: " + reviewId));

		review.setHelpfulCount(review.getHelpfulCount() + 1);
		review = bookReviewRepository.save(review);
		return BookReviewResponse.from(review);
	}

	public BookRatingsSummary getRatingsSummary(Long bookId) {
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));

		Double averageRating = bookReviewRepository.calculateAverageRating(bookId);
		if (averageRating == null) {
			averageRating = 0.0;
		}

		long totalReviews = bookReviewRepository.countByBookId(bookId);

		List<Object[]> distributionData = bookReviewRepository.getRatingDistribution(bookId);
		Map<Integer, Long> ratingDistribution = new HashMap<>();
		for (int i = 1; i <= 5; i++) {
			ratingDistribution.put(i, 0L);
		}
		for (Object[] row : distributionData) {
			Integer rating = (Integer) row[0];
			Long count = (Long) row[1];
			ratingDistribution.put(rating, count);
		}

		return new BookRatingsSummary(bookId, averageRating, totalReviews, ratingDistribution);
	}

	public boolean hasCustomerReviewedBook(Long customerId, Long bookId) {
		return bookReviewRepository.existsByBookIdAndCustomerId(bookId, customerId);
	}

	public boolean verifyPurchase(Long customerId, Long bookId) {
		return salesTransactionRepository.existsByOrderCustomerIdAndBookId(customerId, bookId);
	}
}
