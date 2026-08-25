package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.InventoryRequest;
import com.ahead.newrelictest.medium.dto.InventoryResponse;
import com.ahead.newrelictest.medium.dto.LowStockAlert;
import com.ahead.newrelictest.medium.dto.StockAdjustmentRequest;
import com.ahead.newrelictest.medium.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

	private final InventoryService inventoryService;

	public InventoryController(InventoryService inventoryService) {
		this.inventoryService = inventoryService;
	}

	@GetMapping
	public List<InventoryResponse> findAll() {
		return inventoryService.findAll();
	}

	@GetMapping("/{id}")
	public InventoryResponse findById(@PathVariable Long id) {
		return inventoryService.findById(id);
	}

	@GetMapping("/book/{bookId}")
	public List<InventoryResponse> findByBookId(@PathVariable Long bookId) {
		return inventoryService.findByBookId(bookId);
	}

	@GetMapping("/warehouse/{warehouseId}")
	public List<InventoryResponse> findByWarehouseId(@PathVariable Long warehouseId) {
		return inventoryService.findByWarehouseId(warehouseId);
	}

	@GetMapping("/book/{bookId}/warehouse/{warehouseId}")
	public InventoryResponse findByBookAndWarehouse(@PathVariable Long bookId, @PathVariable Long warehouseId) {
		return inventoryService.findByBookAndWarehouse(bookId, warehouseId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public InventoryResponse create(@Valid @RequestBody InventoryRequest request) {
		return inventoryService.create(request);
	}

	@PutMapping("/{id}")
	public InventoryResponse update(@PathVariable Long id, @Valid @RequestBody InventoryRequest request) {
		return inventoryService.update(id, request);
	}

	@PostMapping("/adjust")
	public InventoryResponse adjustStock(@Valid @RequestBody StockAdjustmentRequest request) {
		return inventoryService.adjustStock(request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		inventoryService.delete(id);
	}

	@GetMapping("/low-stock")
	public List<LowStockAlert> getLowStockAlerts() {
		return inventoryService.getLowStockAlerts();
	}

	@GetMapping("/low-stock/warehouse/{warehouseId}")
	public List<LowStockAlert> getLowStockAlertsByWarehouse(@PathVariable Long warehouseId) {
		return inventoryService.getLowStockAlertsByWarehouse(warehouseId);
	}

	@GetMapping("/book/{bookId}/total")
	public Integer getTotalStockForBook(@PathVariable Long bookId) {
		return inventoryService.getTotalStockForBook(bookId);
	}
}
