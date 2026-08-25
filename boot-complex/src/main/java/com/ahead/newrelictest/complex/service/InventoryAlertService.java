package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.config.CacheConfig;
import com.ahead.newrelictest.complex.entity.Product;
import com.ahead.newrelictest.complex.entity.ReorderRequest;
import com.ahead.newrelictest.complex.repository.ProductRepository;
import com.ahead.newrelictest.complex.repository.ReorderRequestRepository;
import com.ahead.newrelictest.complex.ws.InventoryEventBroadcaster;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class InventoryAlertService {

	private static final List<ReorderRequest.Status> OPEN_STATUSES = List.of(ReorderRequest.Status.PENDING,
			ReorderRequest.Status.SUBMITTED);

	private final ProductRepository productRepository;
	private final ReorderRequestRepository reorderRequestRepository;
	private final InventoryEventBroadcaster inventoryEventBroadcaster;

	public InventoryAlertService(ProductRepository productRepository,
			ReorderRequestRepository reorderRequestRepository,
			InventoryEventBroadcaster inventoryEventBroadcaster) {
		this.productRepository = productRepository;
		this.reorderRequestRepository = reorderRequestRepository;
		this.inventoryEventBroadcaster = inventoryEventBroadcaster;
	}

	public void evaluate(Product product) {
		if (product.getStockQuantity() <= 0) {
			inventoryEventBroadcaster.broadcast("Product #" + product.getId() + " (" + product.getName()
					+ ") is out of stock");
			triggerReorderIfNeeded(product);
		} else if (product.getStockQuantity() <= product.getReorderThreshold()) {
			inventoryEventBroadcaster.broadcast("Product #" + product.getId() + " (" + product.getName()
					+ ") is low on stock: " + product.getStockQuantity() + " remaining");
			triggerReorderIfNeeded(product);
		}
	}

	public void runFullSweep() {
		productRepository.findAll().forEach(this::evaluate);
	}

	public List<ReorderRequest> findAll() {
		return reorderRequestRepository.findAll();
	}

	public List<ReorderRequest> findByStatus(ReorderRequest.Status status) {
		return reorderRequestRepository.findByStatus(status);
	}

	public ReorderRequest findById(Long id) {
		return reorderRequestRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Reorder request not found: " + id));
	}

	public ReorderRequest markSubmitted(Long id) {
		ReorderRequest reorderRequest = findById(id);
		reorderRequest.setStatus(ReorderRequest.Status.SUBMITTED);
		reorderRequest.setSubmittedAt(Instant.now());
		return reorderRequestRepository.save(reorderRequest);
	}

	@Caching(evict = {
			@CacheEvict(value = CacheConfig.PRODUCTS, allEntries = true),
			@CacheEvict(value = CacheConfig.PRODUCT_BY_ID, allEntries = true),
			@CacheEvict(value = CacheConfig.PRODUCT_SEARCH, allEntries = true)
	})
	public ReorderRequest markReceived(Long id) {
		ReorderRequest reorderRequest = findById(id);
		reorderRequest.setStatus(ReorderRequest.Status.RECEIVED);
		reorderRequest.setReceivedAt(Instant.now());

		Product product = reorderRequest.getProduct();
		product.setStockQuantity(product.getStockQuantity() + reorderRequest.getQuantity());
		productRepository.save(product);

		inventoryEventBroadcaster.broadcast("Reorder #" + reorderRequest.getId() + " received: "
				+ reorderRequest.getQuantity() + " unit(s) of product #" + product.getId() + " restocked");

		return reorderRequestRepository.save(reorderRequest);
	}

	public ReorderRequest cancel(Long id) {
		ReorderRequest reorderRequest = findById(id);
		reorderRequest.setStatus(ReorderRequest.Status.CANCELLED);
		return reorderRequestRepository.save(reorderRequest);
	}

	private void triggerReorderIfNeeded(Product product) {
		boolean alreadyOpen = reorderRequestRepository
				.findFirstByProductIdAndStatusIn(product.getId(), OPEN_STATUSES)
				.isPresent();
		if (alreadyOpen) {
			return;
		}

		ReorderRequest reorderRequest = new ReorderRequest();
		reorderRequest.setProduct(product);
		reorderRequest.setSupplier(product.getPreferredSupplier());
		reorderRequest.setQuantity(product.getReorderQuantity());
		reorderRequestRepository.save(reorderRequest);

		inventoryEventBroadcaster.broadcast("Reorder request #" + reorderRequest.getId() + " created for product #"
				+ product.getId() + " (" + product.getName() + "), quantity " + reorderRequest.getQuantity());
	}

}
