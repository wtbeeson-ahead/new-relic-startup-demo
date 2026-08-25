package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.ISBNRequest;
import com.ahead.newrelictest.medium.dto.ISBNResponse;
import com.ahead.newrelictest.medium.service.ISBNService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/isbns")
public class ISBNController {

	private final ISBNService isbnService;

	public ISBNController(ISBNService isbnService) {
		this.isbnService = isbnService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ISBNResponse register(@Valid @RequestBody ISBNRequest request) {
		return isbnService.register(request);
	}

	@GetMapping("/{isbn}")
	public ISBNResponse findByIsbn(@PathVariable String isbn) {
		return isbnService.findByIsbn(isbn);
	}

	@GetMapping("/book/{bookId}")
	public List<ISBNResponse> findByBook(@PathVariable Long bookId) {
		return isbnService.findByBook(bookId);
	}

	@GetMapping("/publisher/{publisherId}")
	public List<ISBNResponse> findByPublisher(@PathVariable Long publisherId) {
		return isbnService.findByPublisher(publisherId);
	}

	@PutMapping("/{id}/deactivate")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deactivate(@PathVariable Long id) {
		isbnService.deactivate(id);
	}

	@PostMapping("/validate")
	public Map<String, Boolean> validateIsbn(@RequestBody Map<String, String> request) {
		String isbn = request.get("isbn");
		boolean valid = isbnService.validateISBN(isbn);
		return Map.of("valid", valid);
	}
}
