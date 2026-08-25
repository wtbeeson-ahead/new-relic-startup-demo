package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.InventoryTransactionResponse;
import com.ahead.newrelictest.medium.entity.InventoryTransaction;
import com.ahead.newrelictest.medium.repository.InventoryTransactionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class InventoryTransactionService {

	private final InventoryTransactionRepository inventoryTransactionRepository;

	public InventoryTransactionService(InventoryTransactionRepository inventoryTransactionRepository) {
		this.inventoryTransactionRepository = inventoryTransactionRepository;
	}

	public List<InventoryTransactionResponse> findAll() {
		return inventoryTransactionRepository.findAll().stream()
				.map(InventoryTransactionResponse::from)
				.collect(Collectors.toList());
	}

	public InventoryTransactionResponse findById(Long id) {
		InventoryTransaction transaction = inventoryTransactionRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Transaction not found: " + id));
		return InventoryTransactionResponse.from(transaction);
	}

	public List<InventoryTransactionResponse> findByInventoryId(Long inventoryId) {
		return inventoryTransactionRepository.findByInventoryIdOrderByTransactionDateDesc(inventoryId).stream()
				.map(InventoryTransactionResponse::from)
				.collect(Collectors.toList());
	}

	public List<InventoryTransactionResponse> findByBookId(Long bookId) {
		return inventoryTransactionRepository.findByBookId(bookId).stream()
				.map(InventoryTransactionResponse::from)
				.collect(Collectors.toList());
	}

	public List<InventoryTransactionResponse> findByDateRange(LocalDateTime start, LocalDateTime end) {
		return inventoryTransactionRepository.findByTransactionDateBetween(start, end).stream()
				.map(InventoryTransactionResponse::from)
				.collect(Collectors.toList());
	}
}
