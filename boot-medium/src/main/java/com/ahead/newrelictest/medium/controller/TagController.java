package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.TagRequest;
import com.ahead.newrelictest.medium.dto.TagResponse;
import com.ahead.newrelictest.medium.dto.UpdateTagRequest;
import com.ahead.newrelictest.medium.entity.Book;
import com.ahead.newrelictest.medium.service.TagService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {

	private final TagService tagService;

	public TagController(TagService tagService) {
		this.tagService = tagService;
	}

	@GetMapping
	public List<TagResponse> getAllTags() {
		return tagService.getAllTags();
	}

	@GetMapping("/{id}")
	public TagResponse getTag(@PathVariable Long id) {
		return tagService.getTag(id);
	}

	@GetMapping("/popular")
	public List<TagResponse> getPopularTags(@RequestParam(defaultValue = "20") int limit) {
		return tagService.getPopularTags(limit);
	}

	@GetMapping("/search")
	public List<TagResponse> searchTags(@RequestParam String q) {
		return tagService.searchTags(q);
	}

	@GetMapping("/{id}/books")
	public List<Book> getBooksWithTag(@PathVariable Long id) {
		return tagService.getBooksWithTag(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public TagResponse createTag(@Valid @RequestBody TagRequest request) {
		return tagService.createTag(request);
	}

	@PutMapping("/{id}")
	public TagResponse updateTag(@PathVariable Long id, @RequestBody UpdateTagRequest request) {
		return tagService.updateTag(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteTag(@PathVariable Long id) {
		tagService.deleteTag(id);
	}
}
