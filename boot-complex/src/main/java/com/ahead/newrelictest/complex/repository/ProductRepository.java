package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

	List<Product> findByCategoryId(Long categoryId);

	List<Product> findTop5ByCategoryIdAndIdNot(Long categoryId, Long id);

}
