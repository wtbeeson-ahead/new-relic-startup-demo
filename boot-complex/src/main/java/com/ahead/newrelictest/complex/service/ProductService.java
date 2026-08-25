package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.config.CacheConfig;
import com.ahead.newrelictest.complex.dto.ProductRequest;
import com.ahead.newrelictest.complex.entity.Category;
import com.ahead.newrelictest.complex.entity.Product;
import com.ahead.newrelictest.complex.entity.Supplier;
import com.ahead.newrelictest.complex.repository.CategoryRepository;
import com.ahead.newrelictest.complex.repository.ProductRepository;
import com.ahead.newrelictest.complex.repository.SupplierRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ProductService {

	private final ProductRepository productRepository;
	private final CategoryRepository categoryRepository;
	private final SupplierRepository supplierRepository;
	private final InventoryAlertService inventoryAlertService;

	@Value("${app.inventory.default-reorder-threshold:10}")
	private int defaultReorderThreshold;

	@Value("${app.inventory.default-reorder-quantity:50}")
	private int defaultReorderQuantity;

	public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository,
			SupplierRepository supplierRepository, InventoryAlertService inventoryAlertService) {
		this.productRepository = productRepository;
		this.categoryRepository = categoryRepository;
		this.supplierRepository = supplierRepository;
		this.inventoryAlertService = inventoryAlertService;
	}

	@Cacheable(CacheConfig.PRODUCTS)
	public List<Product> findAll() {
		return productRepository.findAll();
	}

	@Cacheable(value = CacheConfig.PRODUCT_BY_ID, key = "#id")
	public Product findById(Long id) {
		return productRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Product not found: " + id));
	}

	@Caching(evict = {
			@CacheEvict(value = CacheConfig.PRODUCTS, allEntries = true),
			@CacheEvict(value = CacheConfig.PRODUCT_BY_ID, allEntries = true),
			@CacheEvict(value = CacheConfig.PRODUCT_SEARCH, allEntries = true)
	})
	public Product create(ProductRequest request) {
		Category category = categoryRepository.findById(request.categoryId())
				.orElseThrow(() -> new NoSuchElementException("Category not found: " + request.categoryId()));

		Product product = new Product();
		product.setName(request.name());
		product.setDescription(request.description());
		product.setPrice(request.price());
		product.setStockQuantity(request.stockQuantity());
		product.setCategory(category);
		product.setReorderThreshold(
				request.reorderThreshold() != null ? request.reorderThreshold() : defaultReorderThreshold);
		product.setReorderQuantity(
				request.reorderQuantity() != null ? request.reorderQuantity() : defaultReorderQuantity);
		if (request.preferredSupplierId() != null) {
			Supplier supplier = supplierRepository.findById(request.preferredSupplierId())
					.orElseThrow(() -> new NoSuchElementException(
							"Supplier not found: " + request.preferredSupplierId()));
			product.setPreferredSupplier(supplier);
		}
		return productRepository.save(product);
	}

	@Caching(evict = {
			@CacheEvict(value = CacheConfig.PRODUCTS, allEntries = true),
			@CacheEvict(value = CacheConfig.PRODUCT_BY_ID, allEntries = true),
			@CacheEvict(value = CacheConfig.PRODUCT_SEARCH, allEntries = true)
	})
	public void adjustStock(Long productId, int delta) {
		Product product = findById(productId);
		int newQuantity = product.getStockQuantity() + delta;
		if (newQuantity < 0) {
			throw new IllegalStateException("Insufficient stock for product " + productId + ": requested delta "
					+ delta + " but only " + product.getStockQuantity() + " available");
		}
		product.setStockQuantity(newQuantity);
		productRepository.save(product);
		inventoryAlertService.evaluate(product);
	}

}
