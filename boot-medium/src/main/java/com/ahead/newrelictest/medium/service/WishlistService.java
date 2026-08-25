package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.WishlistRequest;
import com.ahead.newrelictest.medium.dto.WishlistResponse;
import com.ahead.newrelictest.medium.entity.Book;
import com.ahead.newrelictest.medium.entity.Customer;
import com.ahead.newrelictest.medium.entity.Wishlist;
import com.ahead.newrelictest.medium.exception.CustomerNotFoundException;
import com.ahead.newrelictest.medium.repository.BookRepository;
import com.ahead.newrelictest.medium.repository.CustomerRepository;
import com.ahead.newrelictest.medium.repository.WishlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class WishlistService {

	private final WishlistRepository wishlistRepository;
	private final CustomerRepository customerRepository;
	private final BookRepository bookRepository;

	public WishlistService(WishlistRepository wishlistRepository,
						   CustomerRepository customerRepository,
						   BookRepository bookRepository) {
		this.wishlistRepository = wishlistRepository;
		this.customerRepository = customerRepository;
		this.bookRepository = bookRepository;
	}

	public List<WishlistResponse> findByCustomerId(Long customerId) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		return wishlistRepository.findByCustomerId(customerId).stream()
				.map(WishlistResponse::from)
				.collect(Collectors.toList());
	}

	@Transactional
	public WishlistResponse addToWishlist(Long customerId, WishlistRequest request) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		Book book = bookRepository.findById(request.bookId())
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + request.bookId()));

		if (wishlistRepository.existsByCustomerIdAndBookId(customerId, request.bookId())) {
			throw new IllegalArgumentException("Book is already in wishlist");
		}

		Wishlist wishlist = new Wishlist();
		wishlist.setCustomer(customer);
		wishlist.setBook(book);
		wishlist.setPriority(request.priority());
		wishlist.setNotes(request.notes());

		wishlist = wishlistRepository.save(wishlist);
		return WishlistResponse.from(wishlist);
	}

	@Transactional
	public void removeFromWishlist(Long customerId, Long bookId) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		Wishlist wishlist = wishlistRepository.findByCustomerIdAndBookId(customerId, bookId)
				.orElseThrow(() -> new NoSuchElementException("Book not found in wishlist"));

		wishlistRepository.delete(wishlist);
	}

	@Transactional
	public WishlistResponse updateWishlistItem(Long customerId, Long bookId, WishlistRequest request) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		Wishlist wishlist = wishlistRepository.findByCustomerIdAndBookId(customerId, bookId)
				.orElseThrow(() -> new NoSuchElementException("Book not found in wishlist"));

		if (request.priority() != null) {
			wishlist.setPriority(request.priority());
		}
		if (request.notes() != null) {
			wishlist.setNotes(request.notes());
		}

		wishlist = wishlistRepository.save(wishlist);
		return WishlistResponse.from(wishlist);
	}

	public boolean isInWishlist(Long customerId, Long bookId) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		return wishlistRepository.existsByCustomerIdAndBookId(customerId, bookId);
	}

	public long getWishlistCount(Long customerId) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		return wishlistRepository.countByCustomerId(customerId);
	}
}
