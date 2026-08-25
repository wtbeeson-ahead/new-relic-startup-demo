package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.config.CacheConfig;
import com.ahead.newrelictest.complex.dto.SupplierRequest;
import com.ahead.newrelictest.complex.entity.Supplier;
import com.ahead.newrelictest.complex.repository.SupplierRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class SupplierService {

	private final SupplierRepository supplierRepository;

	public SupplierService(SupplierRepository supplierRepository) {
		this.supplierRepository = supplierRepository;
	}

	@Cacheable(CacheConfig.SUPPLIERS)
	public List<Supplier> findAll() {
		return supplierRepository.findAll();
	}

	@Cacheable(value = CacheConfig.SUPPLIER_BY_ID, key = "#id")
	public Supplier findById(Long id) {
		return supplierRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Supplier not found: " + id));
	}

	@Caching(evict = {
			@CacheEvict(value = CacheConfig.SUPPLIERS, allEntries = true),
			@CacheEvict(value = CacheConfig.SUPPLIER_BY_ID, allEntries = true)
	})
	public Supplier create(SupplierRequest request) {
		Supplier supplier = new Supplier();
		supplier.setName(request.name());
		supplier.setContactEmail(request.contactEmail());
		supplier.setLeadTimeDays(request.leadTimeDays());
		return supplierRepository.save(supplier);
	}

}
