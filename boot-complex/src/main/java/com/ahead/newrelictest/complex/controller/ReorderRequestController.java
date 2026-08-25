package com.ahead.newrelictest.complex.controller;

import com.ahead.newrelictest.complex.entity.ReorderRequest;
import com.ahead.newrelictest.complex.service.InventoryAlertService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reorder-requests")
public class ReorderRequestController {

	private final InventoryAlertService inventoryAlertService;

	public ReorderRequestController(InventoryAlertService inventoryAlertService) {
		this.inventoryAlertService = inventoryAlertService;
	}

	@GetMapping
	public List<ReorderRequest> findAll(@RequestParam(required = false) ReorderRequest.Status status) {
		return status != null ? inventoryAlertService.findByStatus(status) : inventoryAlertService.findAll();
	}

	@GetMapping("/{id}")
	public ReorderRequest findById(@PathVariable Long id) {
		return inventoryAlertService.findById(id);
	}

	@PostMapping("/{id}/submit")
	public ReorderRequest submit(@PathVariable Long id) {
		return inventoryAlertService.markSubmitted(id);
	}

	@PostMapping("/{id}/receive")
	public ReorderRequest receive(@PathVariable Long id) {
		return inventoryAlertService.markReceived(id);
	}

	@PostMapping("/{id}/cancel")
	public ReorderRequest cancel(@PathVariable Long id) {
		return inventoryAlertService.cancel(id);
	}

}
