package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.config.CacheConfig;
import com.ahead.newrelictest.complex.dto.PromotionRequest;
import com.ahead.newrelictest.complex.entity.Category;
import com.ahead.newrelictest.complex.entity.Product;
import com.ahead.newrelictest.complex.entity.Promotion;
import com.ahead.newrelictest.complex.repository.CategoryRepository;
import com.ahead.newrelictest.complex.repository.ProductRepository;
import com.ahead.newrelictest.complex.repository.PromotionRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class PromotionService {

	private final PromotionRepository promotionRepository;
	private final ProductRepository productRepository;
	private final CategoryRepository categoryRepository;

	public PromotionService(PromotionRepository promotionRepository, ProductRepository productRepository,
			CategoryRepository categoryRepository) {
		this.promotionRepository = promotionRepository;
		this.productRepository = productRepository;
		this.categoryRepository = categoryRepository;
	}

	@Cacheable(CacheConfig.PROMOTIONS)
	public List<Promotion> findAll() {
		return promotionRepository.findAll();
	}

	@Cacheable(CacheConfig.ACTIVE_PROMOTIONS)
	public List<Promotion> findAllActive() {
		return promotionRepository.findByActiveTrue();
	}

	public Promotion findById(Long id) {
		return promotionRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Promotion not found: " + id));
	}

	@Caching(evict = {
			@CacheEvict(value = CacheConfig.PROMOTIONS, allEntries = true),
			@CacheEvict(value = CacheConfig.ACTIVE_PROMOTIONS, allEntries = true)
	})
	public Promotion create(PromotionRequest request) {
		Promotion promotion = new Promotion();
		promotion.setName(request.name());
		promotion.setType(request.type());
		promotion.setDiscountType(request.discountType());
		promotion.setValue(request.value());
		promotion.setMinQuantity(request.minQuantity());
		promotion.setCustomerTier(request.customerTier());
		promotion.setStartsAt(request.startsAt());
		promotion.setEndsAt(request.endsAt());

		if (request.productId() != null) {
			Product product = productRepository.findById(request.productId())
					.orElseThrow(() -> new NoSuchElementException("Product not found: " + request.productId()));
			promotion.setProduct(product);
		}
		if (request.categoryId() != null) {
			Category category = categoryRepository.findById(request.categoryId())
					.orElseThrow(() -> new NoSuchElementException("Category not found: " + request.categoryId()));
			promotion.setCategory(category);
		}

		return promotionRepository.save(promotion);
	}

	@Caching(evict = {
			@CacheEvict(value = CacheConfig.PROMOTIONS, allEntries = true),
			@CacheEvict(value = CacheConfig.ACTIVE_PROMOTIONS, allEntries = true)
	})
	public Promotion deactivate(Long id) {
		Promotion promotion = findById(id);
		promotion.setActive(false);
		return promotionRepository.save(promotion);
	}

}
