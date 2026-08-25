package com.ahead.newrelictest.complex.config;

import com.ahead.newrelictest.complex.entity.Category;
import com.ahead.newrelictest.complex.entity.Discount;
import com.ahead.newrelictest.complex.entity.Product;
import com.ahead.newrelictest.complex.entity.Supplier;
import com.ahead.newrelictest.complex.service.CategoryService;
import com.ahead.newrelictest.complex.service.DiscountService;
import com.ahead.newrelictest.complex.service.ProductService;
import com.ahead.newrelictest.complex.service.PromotionService;
import com.ahead.newrelictest.complex.service.SupplierService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Eagerly populates every reference-data cache at startup so the first real request never pays
 * the cost of a cold cache. Runs after {@link DataSeeder} (which must finish first so there is
 * data to warm).
 *
 * {@code productSearch} is intentionally NOT warmed here: it is keyed by arbitrary search
 * requests, so there is no meaningful "default" query to pre-populate.
 */
@Component
@Order(1)
public class CacheWarmupRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(CacheWarmupRunner.class);

	private final CategoryService categoryService;
	private final ProductService productService;
	private final SupplierService supplierService;
	private final PromotionService promotionService;
	private final DiscountService discountService;

	public CacheWarmupRunner(CategoryService categoryService, ProductService productService,
			SupplierService supplierService, PromotionService promotionService, DiscountService discountService) {
		this.categoryService = categoryService;
		this.productService = productService;
		this.supplierService = supplierService;
		this.promotionService = promotionService;
		this.discountService = discountService;
	}

	@Override
	public void run(ApplicationArguments args) {
		List<Category> categories = categoryService.findAll();
		categories.forEach(category -> categoryService.findById(category.getId()));

		List<Product> products = productService.findAll();
		products.forEach(product -> productService.findById(product.getId()));

		List<Supplier> suppliers = supplierService.findAll();
		suppliers.forEach(supplier -> supplierService.findById(supplier.getId()));

		promotionService.findAll();
		promotionService.findAllActive();

		List<Discount> discounts = discountService.findAll();
		discounts.forEach(discount -> discountService.findActiveByCode(discount.getCode()));

		log.info("Cache warm-up complete: {} categories, {} products, {} suppliers, {} discounts warmed",
				categories.size(), products.size(), suppliers.size(), discounts.size());
	}

}
