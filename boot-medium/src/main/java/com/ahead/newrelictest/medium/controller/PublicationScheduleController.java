package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.PublicationScheduleRequest;
import com.ahead.newrelictest.medium.dto.PublicationScheduleResponse;
import com.ahead.newrelictest.medium.service.PublicationScheduleService;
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

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/publication-schedules")
public class PublicationScheduleController {

	private final PublicationScheduleService publicationScheduleService;

	public PublicationScheduleController(PublicationScheduleService publicationScheduleService) {
		this.publicationScheduleService = publicationScheduleService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PublicationScheduleResponse create(@Valid @RequestBody PublicationScheduleRequest request) {
		return publicationScheduleService.create(request);
	}

	@GetMapping("/{id}")
	public PublicationScheduleResponse findById(@PathVariable Long id) {
		return publicationScheduleService.findById(id);
	}

	@PutMapping("/{id}")
	public PublicationScheduleResponse update(@PathVariable Long id, @RequestBody PublicationScheduleRequest request) {
		return publicationScheduleService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		publicationScheduleService.delete(id);
	}

	@GetMapping("/book/{bookId}")
	public List<PublicationScheduleResponse> findByBook(@PathVariable Long bookId) {
		return publicationScheduleService.findByBook(bookId);
	}

	@GetMapping("/publisher/{publisherId}")
	public List<PublicationScheduleResponse> findByPublisher(@PathVariable Long publisherId) {
		return publicationScheduleService.findByPublisher(publisherId);
	}

	@GetMapping("/upcoming")
	public List<PublicationScheduleResponse> getUpcoming(@RequestParam(defaultValue = "30") int days) {
		return publicationScheduleService.getUpcomingPublications(days);
	}

	@PutMapping("/{id}/publish")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void recordPublication(@PathVariable Long id, @RequestParam(required = false) LocalDate date) {
		LocalDate publicationDate = (date != null) ? date : LocalDate.now();
		publicationScheduleService.recordActualPublication(id, publicationDate);
	}
}
