package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.config.CacheConfig;
import com.ahead.newrelictest.complex.dto.DiscountRequest;
import com.ahead.newrelictest.complex.entity.Discount;
import com.ahead.newrelictest.complex.repository.DiscountRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class DiscountService {

	private final DiscountRepository discountRepository;

	public DiscountService(DiscountRepository discountRepository) {
		this.discountRepository = discountRepository;
	}

	@Cacheable(CacheConfig.DISCOUNTS)
	public List<Discount> findAll() {
		return discountRepository.findAll();
	}

	public Discount findById(Long id) {
		return discountRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Discount not found: " + id));
	}

	@Cacheable(value = CacheConfig.DISCOUNT_BY_CODE, key = "#code.toUpperCase()")
	public Optional<Discount> findActiveByCode(String code) {
		return discountRepository.findByCodeIgnoreCaseAndActiveTrue(code);
	}

	@CacheEvict(value = CacheConfig.DISCOUNTS, allEntries = true)
	public Discount create(DiscountRequest request) {
		Discount discount = new Discount();
		discount.setCode(request.code().toUpperCase());
		discount.setType(request.type());
		discount.setValue(request.value());
		discount.setMinOrderAmount(request.minOrderAmount());
		discount.setMaxRedemptions(request.maxRedemptions());
		discount.setExpiresAt(request.expiresAt());
		return discountRepository.save(discount);
	}

	@Caching(evict = {
			@CacheEvict(value = CacheConfig.DISCOUNTS, allEntries = true),
			@CacheEvict(value = CacheConfig.DISCOUNT_BY_CODE, key = "#result.code")
	})
	public Discount deactivate(Long id) {
		Discount discount = findById(id);
		discount.setActive(false);
		return discountRepository.save(discount);
	}

	@Caching(evict = {
			@CacheEvict(value = CacheConfig.DISCOUNTS, allEntries = true),
			@CacheEvict(value = CacheConfig.DISCOUNT_BY_CODE, key = "#discount.code")
	})
	public Discount redeem(Discount discount) {
		discount.setRedemptionCount(discount.getRedemptionCount() + 1);
		return discountRepository.save(discount);
	}

}
