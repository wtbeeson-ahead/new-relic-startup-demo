package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.PublisherRequest;
import com.ahead.newrelictest.medium.dto.PublisherResponse;
import com.ahead.newrelictest.medium.dto.PublisherSearchRequest;
import com.ahead.newrelictest.medium.dto.UpdatePublisherRequest;
import com.ahead.newrelictest.medium.entity.PublisherStatus;
import com.ahead.newrelictest.medium.entity.PublisherType;
import com.ahead.newrelictest.medium.service.ContractService;
import com.ahead.newrelictest.medium.service.PublisherService;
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
@RequestMapping("/api/publishers")
public class PublisherController {

	private final PublisherService publisherService;
	private final ContractService contractService;

	public PublisherController(PublisherService publisherService, ContractService contractService) {
		this.publisherService = publisherService;
		this.contractService = contractService;
	}

	@GetMapping
	public List<PublisherResponse> findAll(
			@RequestParam(required = false) String name,
			@RequestParam(required = false) PublisherStatus status,
			@RequestParam(required = false) PublisherType type,
			@RequestParam(required = false) String country
	) {
		if (name != null || status != null || type != null || country != null) {
			PublisherSearchRequest searchRequest = new PublisherSearchRequest(name, status, type, country);
			return publisherService.search(searchRequest);
		}
		return publisherService.findAll();
	}

	@GetMapping("/{id}")
	public PublisherResponse findById(@PathVariable Long id) {
		return publisherService.findById(id);
	}

	@GetMapping("/uuid/{publisherId}")
	public PublisherResponse findByPublisherId(@PathVariable String publisherId) {
		return publisherService.findByPublisherId(publisherId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PublisherResponse create(@Valid @RequestBody PublisherRequest request) {
		return publisherService.create(request);
	}

	@PutMapping("/{id}")
	public PublisherResponse update(@PathVariable Long id, @RequestBody UpdatePublisherRequest request) {
		return publisherService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		publisherService.delete(id);
	}

	@GetMapping("/{id}/contracts")
	public List<?> getContracts(@PathVariable Long id) {
		return contractService.findByPublisher(id);
	}
}
