package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.BookRequest;
import com.ahead.newrelictest.medium.dto.BookSearchRequest;
import com.ahead.newrelictest.medium.dto.BookSearchResponse;
import com.ahead.newrelictest.medium.entity.Book;
import com.ahead.newrelictest.medium.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

	private final BookService bookService;

	public BookController(BookService bookService) {
		this.bookService = bookService;
	}

	@GetMapping
	public List<Book> findAll() {
		return bookService.findAll();
	}

	@GetMapping("/{id}")
	public Book findById(@PathVariable Long id) {
		return bookService.findById(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Book create(@Valid @RequestBody BookRequest request) {
		return bookService.create(request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		bookService.delete(id);
	}

	@PostMapping("/{id}/publishers/{publisherId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void addPublisher(@PathVariable Long id, @PathVariable Long publisherId) {
		bookService.addPublisher(id, publisherId);
	}

	@DeleteMapping("/{id}/publishers/{publisherId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void removePublisher(@PathVariable Long id, @PathVariable Long publisherId) {
		bookService.removePublisher(id, publisherId);
	}

	@GetMapping("/{id}/publishers")
	public List<?> getPublishers(@PathVariable Long id) {
		return bookService.getPublishers(id);
	}

	@PostMapping("/{id}/categories/{categoryId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void addCategory(@PathVariable Long id, @PathVariable Long categoryId) {
		bookService.addCategory(id, categoryId);
	}

	@DeleteMapping("/{id}/categories/{categoryId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void removeCategory(@PathVariable Long id, @PathVariable Long categoryId) {
		bookService.removeCategory(id, categoryId);
	}

	@GetMapping("/{id}/categories")
	public List<?> getCategories(@PathVariable Long id) {
		return bookService.getCategories(id);
	}

	@PostMapping("/{id}/tags/{tagId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void addTag(@PathVariable Long id, @PathVariable Long tagId) {
		bookService.addTag(id, tagId);
	}

	@DeleteMapping("/{id}/tags/{tagId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void removeTag(@PathVariable Long id, @PathVariable Long tagId) {
		bookService.removeTag(id, tagId);
	}

	@GetMapping("/{id}/tags")
	public List<?> getTags(@PathVariable Long id) {
		return bookService.getTags(id);
	}

	@PostMapping("/search")
	public List<BookSearchResponse> searchBooks(@RequestBody BookSearchRequest request) {
		return bookService.searchBooks(request);
	}

}
