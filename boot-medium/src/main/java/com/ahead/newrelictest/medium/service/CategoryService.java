package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.CategoryRequest;
import com.ahead.newrelictest.medium.dto.CategoryResponse;
import com.ahead.newrelictest.medium.dto.CategorySummaryResponse;
import com.ahead.newrelictest.medium.dto.UpdateCategoryRequest;
import com.ahead.newrelictest.medium.entity.Book;
import com.ahead.newrelictest.medium.entity.Category;
import com.ahead.newrelictest.medium.exception.CategoryNotFoundException;
import com.ahead.newrelictest.medium.exception.DuplicateCategoryException;
import com.ahead.newrelictest.medium.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {

	private final CategoryRepository categoryRepository;

	public CategoryService(CategoryRepository categoryRepository) {
		this.categoryRepository = categoryRepository;
	}

	@Transactional
	public CategoryResponse createCategory(CategoryRequest request) {
		if (categoryRepository.findBySlug(request.slug()).isPresent()) {
			throw new DuplicateCategoryException("Category with slug '" + request.slug() + "' already exists");
		}

		if (categoryRepository.findByName(request.name()).isPresent()) {
			throw new DuplicateCategoryException("Category with name '" + request.name() + "' already exists");
		}

		Category category = new Category();
		category.setName(request.name());
		category.setDescription(request.description());
		category.setSlug(request.slug());
		category.setDisplayOrder(request.displayOrder());

		if (request.parentId() != null) {
			Category parent = categoryRepository.findById(request.parentId())
					.orElseThrow(() -> new CategoryNotFoundException("Parent category not found: " + request.parentId()));
			category.setParentCategory(parent);
		}

		return CategoryResponse.from(categoryRepository.save(category));
	}

	@Transactional
	public CategoryResponse updateCategory(Long id, UpdateCategoryRequest request) {
		Category category = categoryRepository.findById(id)
				.orElseThrow(() -> new CategoryNotFoundException("Category not found: " + id));

		if (request.name() != null) {
			categoryRepository.findByName(request.name()).ifPresent(existing -> {
				if (!existing.getId().equals(id)) {
					throw new DuplicateCategoryException("Category with name '" + request.name() + "' already exists");
				}
			});
			category.setName(request.name());
		}

		if (request.description() != null) {
			category.setDescription(request.description());
		}

		if (request.slug() != null) {
			categoryRepository.findBySlug(request.slug()).ifPresent(existing -> {
				if (!existing.getId().equals(id)) {
					throw new DuplicateCategoryException("Category with slug '" + request.slug() + "' already exists");
				}
			});
			category.setSlug(request.slug());
		}

		if (request.displayOrder() != null) {
			category.setDisplayOrder(request.displayOrder());
		}

		if (request.parentId() != null) {
			Category parent = categoryRepository.findById(request.parentId())
					.orElseThrow(() -> new CategoryNotFoundException("Parent category not found: " + request.parentId()));
			category.setParentCategory(parent);
		}

		return CategoryResponse.from(categoryRepository.save(category));
	}

	@Transactional
	public void deleteCategory(Long id) {
		Category category = categoryRepository.findById(id)
				.orElseThrow(() -> new CategoryNotFoundException("Category not found: " + id));

		if (!category.getChildCategories().isEmpty()) {
			throw new IllegalStateException("Cannot delete category with child categories");
		}

		categoryRepository.delete(category);
	}

	public CategoryResponse getCategory(Long id) {
		Category category = categoryRepository.findById(id)
				.orElseThrow(() -> new CategoryNotFoundException("Category not found: " + id));
		return CategoryResponse.from(category);
	}

	public List<CategoryResponse> getAllCategories() {
		return categoryRepository.findAll().stream()
				.map(CategoryResponse::from)
				.collect(Collectors.toList());
	}

	public List<CategorySummaryResponse> getRootCategories() {
		return categoryRepository.findByParentCategoryIsNull().stream()
				.map(CategorySummaryResponse::from)
				.collect(Collectors.toList());
	}

	public List<CategorySummaryResponse> getChildCategories(Long parentId) {
		return categoryRepository.findByParentCategoryId(parentId).stream()
				.map(CategorySummaryResponse::from)
				.collect(Collectors.toList());
	}

	public List<CategoryResponse> getCategoryHierarchy() {
		return categoryRepository.findByParentCategoryIsNull().stream()
				.map(CategoryResponse::from)
				.collect(Collectors.toList());
	}

	public List<Book> getBooksInCategory(Long categoryId) {
		Category category = categoryRepository.findById(categoryId)
				.orElseThrow(() -> new CategoryNotFoundException("Category not found: " + categoryId));
		return category.getBooks();
	}
}
