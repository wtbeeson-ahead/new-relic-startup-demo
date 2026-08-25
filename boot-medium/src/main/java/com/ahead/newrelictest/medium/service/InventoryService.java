package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.InventoryRequest;
import com.ahead.newrelictest.medium.dto.InventoryResponse;
import com.ahead.newrelictest.medium.dto.LowStockAlert;
import com.ahead.newrelictest.medium.dto.StockAdjustmentRequest;
import com.ahead.newrelictest.medium.entity.Book;
import com.ahead.newrelictest.medium.entity.Inventory;
import com.ahead.newrelictest.medium.entity.InventoryTransaction;
import com.ahead.newrelictest.medium.entity.TransactionType;
import com.ahead.newrelictest.medium.entity.Warehouse;
import com.ahead.newrelictest.medium.exception.DuplicateInventoryException;
import com.ahead.newrelictest.medium.exception.InsufficientStockException;
import com.ahead.newrelictest.medium.repository.BookRepository;
import com.ahead.newrelictest.medium.repository.InventoryRepository;
import com.ahead.newrelictest.medium.repository.InventoryTransactionRepository;
import com.ahead.newrelictest.medium.repository.WarehouseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class InventoryService {

	private final InventoryRepository inventoryRepository;
	private final InventoryTransactionRepository inventoryTransactionRepository;
	private final BookRepository bookRepository;
	private final WarehouseRepository warehouseRepository;

	public InventoryService(InventoryRepository inventoryRepository,
							InventoryTransactionRepository inventoryTransactionRepository,
							BookRepository bookRepository,
							WarehouseRepository warehouseRepository) {
		this.inventoryRepository = inventoryRepository;
		this.inventoryTransactionRepository = inventoryTransactionRepository;
		this.bookRepository = bookRepository;
		this.warehouseRepository = warehouseRepository;
	}

	public List<InventoryResponse> findAll() {
		return inventoryRepository.findAll().stream()
				.map(InventoryResponse::from)
				.collect(Collectors.toList());
	}

	public InventoryResponse findById(Long id) {
		Inventory inventory = inventoryRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Inventory not found: " + id));
		return InventoryResponse.from(inventory);
	}

	public List<InventoryResponse> findByBookId(Long bookId) {
		return inventoryRepository.findByBookId(bookId).stream()
				.map(InventoryResponse::from)
				.collect(Collectors.toList());
	}

	public List<InventoryResponse> findByWarehouseId(Long warehouseId) {
		return inventoryRepository.findByWarehouseId(warehouseId).stream()
				.map(InventoryResponse::from)
				.collect(Collectors.toList());
	}

	public InventoryResponse findByBookAndWarehouse(Long bookId, Long warehouseId) {
		Inventory inventory = inventoryRepository.findByBookIdAndWarehouseId(bookId, warehouseId)
				.orElseThrow(() -> new NoSuchElementException(
						"Inventory not found for book " + bookId + " at warehouse " + warehouseId));
		return InventoryResponse.from(inventory);
	}

	@Transactional
	public InventoryResponse create(InventoryRequest request) {
		if (inventoryRepository.findByBookIdAndWarehouseId(request.bookId(), request.warehouseId()).isPresent()) {
			throw new DuplicateInventoryException(
					"Inventory already exists for book " + request.bookId() + " at warehouse " + request.warehouseId());
		}

		Book book = bookRepository.findById(request.bookId())
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + request.bookId()));

		Warehouse warehouse = warehouseRepository.findById(request.warehouseId())
				.orElseThrow(() -> new NoSuchElementException("Warehouse not found: " + request.warehouseId()));

		Inventory inventory = new Inventory();
		inventory.setBook(book);
		inventory.setWarehouse(warehouse);
		inventory.setQuantityAvailable(request.quantityAvailable() != null ? request.quantityAvailable() : 0);
		inventory.setQuantityReserved(request.quantityReserved() != null ? request.quantityReserved() : 0);
		inventory.setReorderPoint(request.reorderPoint() != null ? request.reorderPoint() : 10);
		inventory.setReorderQuantity(request.reorderQuantity() != null ? request.reorderQuantity() : 50);

		inventory = inventoryRepository.save(inventory);
		return InventoryResponse.from(inventory);
	}

	@Transactional
	public InventoryResponse update(Long id, InventoryRequest request) {
		Inventory inventory = inventoryRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Inventory not found: " + id));

		if (request.quantityAvailable() != null) {
			inventory.setQuantityAvailable(request.quantityAvailable());
		}
		if (request.quantityReserved() != null) {
			inventory.setQuantityReserved(request.quantityReserved());
		}
		if (request.reorderPoint() != null) {
			inventory.setReorderPoint(request.reorderPoint());
		}
		if (request.reorderQuantity() != null) {
			inventory.setReorderQuantity(request.reorderQuantity());
		}

		inventory = inventoryRepository.save(inventory);
		return InventoryResponse.from(inventory);
	}

	@Transactional
	public InventoryResponse adjustStock(StockAdjustmentRequest request) {
		Inventory inventory = inventoryRepository.findById(request.inventoryId())
				.orElseThrow(() -> new NoSuchElementException("Inventory not found: " + request.inventoryId()));

		int quantityBefore = inventory.getQuantityAvailable();
		int quantityAfter = quantityBefore + request.quantityChange();

		if (quantityAfter < 0) {
			throw new InsufficientStockException(
					"Insufficient stock. Current: " + quantityBefore + ", Requested change: " + request.quantityChange());
		}

		inventory.setQuantityAvailable(quantityAfter);

		if (request.type() == TransactionType.RESTOCK) {
			inventory.setLastRestocked(LocalDateTime.now());
		}

		inventory = inventoryRepository.save(inventory);

		InventoryTransaction transaction = new InventoryTransaction();
		transaction.setInventory(inventory);
		transaction.setType(request.type());
		transaction.setQuantityChange(request.quantityChange());
		transaction.setQuantityBefore(quantityBefore);
		transaction.setQuantityAfter(quantityAfter);
		transaction.setReason(request.reason());
		transaction.setReferenceNumber(request.referenceNumber());
		transaction.setTransactionDate(LocalDateTime.now());
		transaction.setPerformedBy("system");

		inventoryTransactionRepository.save(transaction);

		return InventoryResponse.from(inventory);
	}

	public void delete(Long id) {
		if (!inventoryRepository.existsById(id)) {
			throw new NoSuchElementException("Inventory not found: " + id);
		}
		inventoryRepository.deleteById(id);
	}

	public List<LowStockAlert> getLowStockAlerts() {
		return inventoryRepository.findLowStockItems().stream()
				.map(LowStockAlert::from)
				.collect(Collectors.toList());
	}

	public List<LowStockAlert> getLowStockAlertsByWarehouse(Long warehouseId) {
		return inventoryRepository.findLowStockItemsByWarehouse(warehouseId).stream()
				.map(LowStockAlert::from)
				.collect(Collectors.toList());
	}

	public Integer getTotalStockForBook(Long bookId) {
		return inventoryRepository.findByBookId(bookId).stream()
				.mapToInt(Inventory::getQuantityAvailable)
				.sum();
	}

	@Transactional
	public void reserveStock(Long bookId, Long warehouseId, Integer quantity) {
		Inventory inventory = inventoryRepository.findByBookIdAndWarehouseId(bookId, warehouseId)
				.orElseThrow(() -> new NoSuchElementException(
						"Inventory not found for book " + bookId + " at warehouse " + warehouseId));

		if (inventory.getQuantityAvailable() < quantity) {
			throw new InsufficientStockException(
					"Insufficient stock. Available: " + inventory.getQuantityAvailable() + ", Requested: " + quantity);
		}

		inventory.setQuantityAvailable(inventory.getQuantityAvailable() - quantity);
		inventory.setQuantityReserved(inventory.getQuantityReserved() + quantity);
		inventoryRepository.save(inventory);

		InventoryTransaction transaction = new InventoryTransaction();
		transaction.setInventory(inventory);
		transaction.setType(TransactionType.ADJUSTMENT);
		transaction.setQuantityChange(-quantity);
		transaction.setQuantityBefore(inventory.getQuantityAvailable() + quantity);
		transaction.setQuantityAfter(inventory.getQuantityAvailable());
		transaction.setReason("Stock reserved for order");
		transaction.setTransactionDate(LocalDateTime.now());
		transaction.setPerformedBy("system");
		inventoryTransactionRepository.save(transaction);
	}

	@Transactional
	public void releaseReservedStock(Long bookId, Long warehouseId, Integer quantity) {
		Inventory inventory = inventoryRepository.findByBookIdAndWarehouseId(bookId, warehouseId)
				.orElseThrow(() -> new NoSuchElementException(
						"Inventory not found for book " + bookId + " at warehouse " + warehouseId));

		if (inventory.getQuantityReserved() < quantity) {
			throw new IllegalStateException(
					"Cannot release more stock than reserved. Reserved: " + inventory.getQuantityReserved() + ", Requested: " + quantity);
		}

		inventory.setQuantityReserved(inventory.getQuantityReserved() - quantity);
		inventory.setQuantityAvailable(inventory.getQuantityAvailable() + quantity);
		inventoryRepository.save(inventory);

		InventoryTransaction transaction = new InventoryTransaction();
		transaction.setInventory(inventory);
		transaction.setType(TransactionType.ADJUSTMENT);
		transaction.setQuantityChange(quantity);
		transaction.setQuantityBefore(inventory.getQuantityAvailable() - quantity);
		transaction.setQuantityAfter(inventory.getQuantityAvailable());
		transaction.setReason("Reserved stock released");
		transaction.setTransactionDate(LocalDateTime.now());
		transaction.setPerformedBy("system");
		inventoryTransactionRepository.save(transaction);
	}

	@Transactional
	public void commitReservedStock(Long bookId, Long warehouseId, Integer quantity) {
		Inventory inventory = inventoryRepository.findByBookIdAndWarehouseId(bookId, warehouseId)
				.orElseThrow(() -> new NoSuchElementException(
						"Inventory not found for book " + bookId + " at warehouse " + warehouseId));

		if (inventory.getQuantityReserved() < quantity) {
			throw new IllegalStateException(
					"Cannot commit more stock than reserved. Reserved: " + inventory.getQuantityReserved() + ", Requested: " + quantity);
		}

		inventory.setQuantityReserved(inventory.getQuantityReserved() - quantity);
		inventoryRepository.save(inventory);

		InventoryTransaction transaction = new InventoryTransaction();
		transaction.setInventory(inventory);
		transaction.setType(TransactionType.SALE);
		transaction.setQuantityChange(-quantity);
		transaction.setQuantityBefore(inventory.getQuantityReserved() + quantity);
		transaction.setQuantityAfter(inventory.getQuantityReserved());
		transaction.setReason("Reserved stock committed (sold)");
		transaction.setTransactionDate(LocalDateTime.now());
		transaction.setPerformedBy("system");
		inventoryTransactionRepository.save(transaction);
	}
}
