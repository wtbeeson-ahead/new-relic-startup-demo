package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.BookMetadataRequest;
import com.ahead.newrelictest.medium.dto.BookMetadataResponse;
import com.ahead.newrelictest.medium.dto.UpdateBookMetadataRequest;
import com.ahead.newrelictest.medium.service.BookMetadataService;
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

@RestController
@RequestMapping("/api/books/{bookId}/metadata")
public class BookMetadataController {

	private final BookMetadataService bookMetadataService;

	public BookMetadataController(BookMetadataService bookMetadataService) {
		this.bookMetadataService = bookMetadataService;
	}

	@GetMapping
	public BookMetadataResponse getMetadata(@PathVariable Long bookId) {
		return bookMetadataService.getMetadata(bookId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public BookMetadataResponse createOrUpdateMetadata(@PathVariable Long bookId, @Valid @RequestBody BookMetadataRequest request) {
		return bookMetadataService.createOrUpdateMetadata(bookId, request);
	}

	@PutMapping
	public BookMetadataResponse updateMetadata(@PathVariable Long bookId, @RequestBody UpdateBookMetadataRequest request) {
		return bookMetadataService.updateMetadata(bookId, request);
	}

	@DeleteMapping
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteMetadata(@PathVariable Long bookId) {
		bookMetadataService.deleteMetadata(bookId);
	}
}
