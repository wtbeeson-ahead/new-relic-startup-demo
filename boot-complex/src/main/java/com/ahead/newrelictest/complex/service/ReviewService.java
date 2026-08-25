package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.config.CacheConfig;
import com.ahead.newrelictest.complex.dto.ReviewRequest;
import com.ahead.newrelictest.complex.entity.Customer;
import com.ahead.newrelictest.complex.entity.Product;
import com.ahead.newrelictest.complex.entity.Review;
import com.ahead.newrelictest.complex.repository.CustomerRepository;
import com.ahead.newrelictest.complex.repository.OrderItemRepository;
import com.ahead.newrelictest.complex.repository.ProductRepository;
import com.ahead.newrelictest.complex.repository.ReviewRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ReviewService {

	private final ReviewRepository reviewRepository;
	private final ProductRepository productRepository;
	private final CustomerRepository customerRepository;
	private final OrderItemRepository orderItemRepository;

	public ReviewService(ReviewRepository reviewRepository, ProductRepository productRepository,
			CustomerRepository customerRepository, OrderItemRepository orderItemRepository) {
		this.reviewRepository = reviewRepository;
		this.productRepository = productRepository;
		this.customerRepository = customerRepository;
		this.orderItemRepository = orderItemRepository;
	}

	@Caching(evict = {
			@CacheEvict(value = CacheConfig.PRODUCTS, allEntries = true),
			@CacheEvict(value = CacheConfig.PRODUCT_BY_ID, allEntries = true),
			@CacheEvict(value = CacheConfig.PRODUCT_SEARCH, allEntries = true)
	})
	public Review submit(Long productId, ReviewRequest request) {
		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new NoSuchElementException("Product not found: " + productId));
		Customer customer = customerRepository.findById(request.customerId())
				.orElseThrow(() -> new NoSuchElementException("Customer not found: " + request.customerId()));

		boolean purchased = orderItemRepository.existsByProductIdAndOrder_CustomerId(productId, customer.getId());
		if (!purchased) {
			throw new IllegalStateException(
					"Customer " + customer.getId() + " has not purchased product " + productId
							+ " and cannot submit a review");
		}

		Review review = new Review();
		review.setProduct(product);
		review.setCustomer(customer);
		review.setRating(request.rating());
		review.setTitle(request.title());
		review.setComment(request.comment());
		review.setVerifiedPurchase(true);
		review.setStatus(Review.Status.VISIBLE);
		reviewRepository.save(review);

		recalculateRating(product);
		return review;
	}

	public List<Review> findByProduct(Long productId) {
		return reviewRepository.findByProductIdAndStatus(productId, Review.Status.VISIBLE);
	}

	public List<Review> findAllForModeration(Review.Status status) {
		return status != null ? reviewRepository.findByStatus(status) : reviewRepository.findAll();
	}

	public Review findById(Long id) {
		return reviewRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Review not found: " + id));
	}

	@Caching(evict = {
			@CacheEvict(value = CacheConfig.PRODUCTS, allEntries = true),
			@CacheEvict(value = CacheConfig.PRODUCT_BY_ID, allEntries = true),
			@CacheEvict(value = CacheConfig.PRODUCT_SEARCH, allEntries = true)
	})
	public Review flag(Long id) {
		Review review = findById(id);
		review.setStatus(Review.Status.FLAGGED);
		review.setModeratedAt(Instant.now());
		reviewRepository.save(review);
		recalculateRating(review.getProduct());
		return review;
	}

	@Caching(evict = {
			@CacheEvict(value = CacheConfig.PRODUCTS, allEntries = true),
			@CacheEvict(value = CacheConfig.PRODUCT_BY_ID, allEntries = true),
			@CacheEvict(value = CacheConfig.PRODUCT_SEARCH, allEntries = true)
	})
	public Review remove(Long id) {
		Review review = findById(id);
		review.setStatus(Review.Status.REMOVED);
		review.setModeratedAt(Instant.now());
		reviewRepository.save(review);
		recalculateRating(review.getProduct());
		return review;
	}

	private void recalculateRating(Product product) {
		Double average = reviewRepository.findAverageRating(product.getId());
		long count = reviewRepository.countByProductIdAndStatus(product.getId(), Review.Status.VISIBLE);
		product.setAverageRating(average != null ? average : 0.0);
		product.setReviewCount((int) count);
		productRepository.save(product);
	}

}
