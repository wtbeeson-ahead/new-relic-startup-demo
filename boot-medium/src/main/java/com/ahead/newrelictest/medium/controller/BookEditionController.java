package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.BookEditionRequest;
import com.ahead.newrelictest.medium.dto.BookEditionResponse;
import com.ahead.newrelictest.medium.dto.UpdateBookEditionRequest;
import com.ahead.newrelictest.medium.entity.EditionType;
import com.ahead.newrelictest.medium.service.BookEditionService;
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
@RequestMapping("/api/editions")
public class BookEditionController {

	private final BookEditionService bookEditionService;

	public BookEditionController(BookEditionService bookEditionService) {
		this.bookEditionService = bookEditionService;
	}

	@GetMapping("/{id}")
	public BookEditionResponse getEdition(@PathVariable Long id) {
		return bookEditionService.getEdition(id);
	}

	@GetMapping("/book/{bookId}")
	public List<BookEditionResponse> getEditionsByBook(@PathVariable Long bookId) {
		return bookEditionService.getEditionsByBook(bookId);
	}

	@GetMapping("/isbn/{isbn}")
	public BookEditionResponse getEditionByISBN(@PathVariable String isbn) {
		return bookEditionService.getEditionByISBN(isbn);
	}

	@GetMapping("/format/{format}")
	public List<BookEditionResponse> getEditionsByFormat(@PathVariable EditionType format) {
		return bookEditionService.getEditionsByFormat(format);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public BookEditionResponse createEdition(@Valid @RequestBody BookEditionRequest request) {
		return bookEditionService.createEdition(request);
	}

	@PutMapping("/{id}")
	public BookEditionResponse updateEdition(@PathVariable Long id, @RequestBody UpdateBookEditionRequest request) {
		return bookEditionService.updateEdition(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteEdition(@PathVariable Long id) {
		bookEditionService.deleteEdition(id);
	}
}
