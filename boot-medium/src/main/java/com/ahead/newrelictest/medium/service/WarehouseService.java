package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.WarehouseRequest;
import com.ahead.newrelictest.medium.entity.Warehouse;
import com.ahead.newrelictest.medium.repository.WarehouseRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class WarehouseService {

	private final WarehouseRepository warehouseRepository;

	public WarehouseService(WarehouseRepository warehouseRepository) {
		this.warehouseRepository = warehouseRepository;
	}

	public List<Warehouse> findAll() {
		return warehouseRepository.findAll();
	}

	public List<Warehouse> findActive() {
		return warehouseRepository.findByActiveTrue();
	}

	public Warehouse findById(Long id) {
		return warehouseRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Warehouse not found: " + id));
	}

	public Warehouse findByCode(String code) {
		return warehouseRepository.findByCode(code)
				.orElseThrow(() -> new NoSuchElementException("Warehouse not found with code: " + code));
	}

	public Warehouse create(WarehouseRequest request) {
		Warehouse warehouse = new Warehouse();
		warehouse.setName(request.name());
		warehouse.setCode(request.code());
		warehouse.setAddress(request.address());
		warehouse.setCity(request.city());
		warehouse.setCountry(request.country());
		warehouse.setActive(request.active() != null ? request.active() : true);
		return warehouseRepository.save(warehouse);
	}

	public Warehouse update(Long id, WarehouseRequest request) {
		Warehouse warehouse = findById(id);
		warehouse.setName(request.name());
		warehouse.setCode(request.code());
		warehouse.setAddress(request.address());
		warehouse.setCity(request.city());
		warehouse.setCountry(request.country());
		if (request.active() != null) {
			warehouse.setActive(request.active());
		}
		return warehouseRepository.save(warehouse);
	}

	public void delete(Long id) {
		Warehouse warehouse = findById(id);
		warehouse.setActive(false);
		warehouseRepository.save(warehouse);
	}
}
