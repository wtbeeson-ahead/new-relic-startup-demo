package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.CategoryRequest;
import com.ahead.newrelictest.medium.dto.CategoryResponse;
import com.ahead.newrelictest.medium.dto.CategorySummaryResponse;
import com.ahead.newrelictest.medium.dto.UpdateCategoryRequest;
import com.ahead.newrelictest.medium.entity.Book;
import com.ahead.newrelictest.medium.service.CategoryService;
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
@RequestMapping("/api/categories")
public class CategoryController {

	private final CategoryService categoryService;

	public CategoryController(CategoryService categoryService) {
		this.categoryService = categoryService;
	}

	@GetMapping
	public List<CategoryResponse> getAllCategories() {
		return categoryService.getAllCategories();
	}

	@GetMapping("/{id}")
	public CategoryResponse getCategory(@PathVariable Long id) {
		return categoryService.getCategory(id);
	}

	@GetMapping("/root")
	public List<CategorySummaryResponse> getRootCategories() {
		return categoryService.getRootCategories();
	}

	@GetMapping("/{id}/children")
	public List<CategorySummaryResponse> getChildCategories(@PathVariable Long id) {
		return categoryService.getChildCategories(id);
	}

	@GetMapping("/{id}/books")
	public List<Book> getBooksInCategory(@PathVariable Long id) {
		return categoryService.getBooksInCategory(id);
	}

	@GetMapping("/hierarchy")
	public List<CategoryResponse> getCategoryHierarchy() {
		return categoryService.getCategoryHierarchy();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CategoryResponse createCategory(@Valid @RequestBody CategoryRequest request) {
		return categoryService.createCategory(request);
	}

	@PutMapping("/{id}")
	public CategoryResponse updateCategory(@PathVariable Long id, @RequestBody UpdateCategoryRequest request) {
		return categoryService.updateCategory(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteCategory(@PathVariable Long id) {
		categoryService.deleteCategory(id);
	}
}
