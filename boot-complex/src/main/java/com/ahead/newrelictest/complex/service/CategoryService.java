package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.config.CacheConfig;
import com.ahead.newrelictest.complex.dto.CategoryRequest;
import com.ahead.newrelictest.complex.entity.Category;
import com.ahead.newrelictest.complex.repository.CategoryRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CategoryService {

	private final CategoryRepository categoryRepository;

	public CategoryService(CategoryRepository categoryRepository) {
		this.categoryRepository = categoryRepository;
	}

	@Cacheable(CacheConfig.CATEGORIES)
	public List<Category> findAll() {
		return categoryRepository.findAll();
	}

	@Cacheable(value = CacheConfig.CATEGORY_BY_ID, key = "#id")
	public Category findById(Long id) {
		return categoryRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Category not found: " + id));
	}

	@Caching(evict = {
			@CacheEvict(value = CacheConfig.CATEGORIES, allEntries = true),
			@CacheEvict(value = CacheConfig.CATEGORY_BY_ID, allEntries = true)
	})
	public Category create(CategoryRequest request) {
		Category category = new Category();
		category.setName(request.name());
		return categoryRepository.save(category);
	}

}
