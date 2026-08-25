package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.WarehouseRequest;
import com.ahead.newrelictest.medium.entity.Warehouse;
import com.ahead.newrelictest.medium.service.WarehouseService;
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
@RequestMapping("/api/warehouses")
public class WarehouseController {

	private final WarehouseService warehouseService;

	public WarehouseController(WarehouseService warehouseService) {
		this.warehouseService = warehouseService;
	}

	@GetMapping
	public List<Warehouse> findAll() {
		return warehouseService.findAll();
	}

	@GetMapping("/active")
	public List<Warehouse> findActive() {
		return warehouseService.findActive();
	}

	@GetMapping("/{id}")
	public Warehouse findById(@PathVariable Long id) {
		return warehouseService.findById(id);
	}

	@GetMapping("/code/{code}")
	public Warehouse findByCode(@PathVariable String code) {
		return warehouseService.findByCode(code);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Warehouse create(@Valid @RequestBody WarehouseRequest request) {
		return warehouseService.create(request);
	}

	@PutMapping("/{id}")
	public Warehouse update(@PathVariable Long id, @Valid @RequestBody WarehouseRequest request) {
		return warehouseService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		warehouseService.delete(id);
	}
}
