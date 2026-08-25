package com.ahead.newrelictest.complex.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Explicit Caffeine-backed {@link CacheManager} for all named caches used across the app.
 *
 * Cache names are registered up front so that a typo in a {@code @Cacheable}/{@code @CacheEvict}
 * annotation results in an error rather than silently creating a new, unmanaged cache.
 */
@Configuration
public class CacheConfig {

	public static final String CATEGORIES = "categories";
	public static final String CATEGORY_BY_ID = "categoryById";
	public static final String PRODUCTS = "products";
	public static final String PRODUCT_BY_ID = "productById";
	public static final String PRODUCT_SEARCH = "productSearch";
	public static final String SUPPLIERS = "suppliers";
	public static final String SUPPLIER_BY_ID = "supplierById";
	public static final String PROMOTIONS = "promotions";
	public static final String ACTIVE_PROMOTIONS = "activePromotions";
	public static final String DISCOUNTS = "discounts";
	public static final String DISCOUNT_BY_CODE = "discountByCode";

	@Bean
	public CacheManager cacheManager() {
		CaffeineCacheManager cacheManager = new CaffeineCacheManager(
				CATEGORIES, CATEGORY_BY_ID, PRODUCTS, PRODUCT_BY_ID, PRODUCT_SEARCH, SUPPLIERS, SUPPLIER_BY_ID,
				PROMOTIONS, ACTIVE_PROMOTIONS, DISCOUNTS, DISCOUNT_BY_CODE);
		cacheManager.setAllowNullValues(true);
		cacheManager.setCaffeine(Caffeine.newBuilder()
				.maximumSize(1000)
				.expireAfterWrite(30, TimeUnit.MINUTES));
		return cacheManager;
	}

	public static List<String> allCacheNames() {
		return List.of(CATEGORIES, CATEGORY_BY_ID, PRODUCTS, PRODUCT_BY_ID, PRODUCT_SEARCH, SUPPLIERS,
				SUPPLIER_BY_ID, PROMOTIONS, ACTIVE_PROMOTIONS, DISCOUNTS, DISCOUNT_BY_CODE);
	}

}
