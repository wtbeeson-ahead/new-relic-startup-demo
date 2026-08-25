package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.InventoryTransactionResponse;
import com.ahead.newrelictest.medium.service.InventoryTransactionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/inventory-transactions")
public class InventoryTransactionController {

	private final InventoryTransactionService inventoryTransactionService;

	public InventoryTransactionController(InventoryTransactionService inventoryTransactionService) {
		this.inventoryTransactionService = inventoryTransactionService;
	}

	@GetMapping
	public List<InventoryTransactionResponse> findAll() {
		return inventoryTransactionService.findAll();
	}

	@GetMapping("/{id}")
	public InventoryTransactionResponse findById(@PathVariable Long id) {
		return inventoryTransactionService.findById(id);
	}

	@GetMapping("/inventory/{inventoryId}")
	public List<InventoryTransactionResponse> findByInventoryId(@PathVariable Long inventoryId) {
		return inventoryTransactionService.findByInventoryId(inventoryId);
	}

	@GetMapping("/book/{bookId}")
	public List<InventoryTransactionResponse> findByBookId(@PathVariable Long bookId) {
		return inventoryTransactionService.findByBookId(bookId);
	}

	@GetMapping("/date-range")
	public List<InventoryTransactionResponse> findByDateRange(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
		return inventoryTransactionService.findByDateRange(start, end);
	}
}
