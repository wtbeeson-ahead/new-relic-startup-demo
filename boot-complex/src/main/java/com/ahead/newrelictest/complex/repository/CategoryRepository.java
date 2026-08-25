package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
