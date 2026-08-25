package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
}
