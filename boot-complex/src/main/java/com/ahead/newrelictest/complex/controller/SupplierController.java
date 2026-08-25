package com.ahead.newrelictest.complex.controller;

import com.ahead.newrelictest.complex.dto.SupplierRequest;
import com.ahead.newrelictest.complex.entity.Supplier;
import com.ahead.newrelictest.complex.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

	private final SupplierService supplierService;

	public SupplierController(SupplierService supplierService) {
		this.supplierService = supplierService;
	}

	@GetMapping
	public List<Supplier> findAll() {
		return supplierService.findAll();
	}

	@GetMapping("/{id}")
	public Supplier findById(@PathVariable Long id) {
		return supplierService.findById(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Supplier create(@Valid @RequestBody SupplierRequest request) {
		return supplierService.create(request);
	}

}
