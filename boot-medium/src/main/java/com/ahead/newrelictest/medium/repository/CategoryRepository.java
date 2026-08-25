package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

	List<Category> findByParentCategoryIsNull();

	List<Category> findByParentCategoryId(Long parentId);

	Optional<Category> findBySlug(String slug);

	Optional<Category> findByName(String name);

	List<Category> findByNameContainingIgnoreCase(String name);

}
