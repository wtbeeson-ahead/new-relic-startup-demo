package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.BookEditionSummaryResponse;
import com.ahead.newrelictest.medium.dto.SeriesRequest;
import com.ahead.newrelictest.medium.dto.SeriesResponse;
import com.ahead.newrelictest.medium.dto.UpdateSeriesRequest;
import com.ahead.newrelictest.medium.service.SeriesService;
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
@RequestMapping("/api/series")
public class SeriesController {

	private final SeriesService seriesService;

	public SeriesController(SeriesService seriesService) {
		this.seriesService = seriesService;
	}

	@GetMapping
	public List<SeriesResponse> getAllSeries() {
		return seriesService.getAllSeries();
	}

	@GetMapping("/{id}")
	public SeriesResponse getSeries(@PathVariable Long id) {
		return seriesService.getSeries(id);
	}

	@GetMapping("/search")
	public List<SeriesResponse> searchSeries(@RequestParam String q) {
		return seriesService.searchSeries(q);
	}

	@GetMapping("/{id}/books")
	public List<BookEditionSummaryResponse> getBooksInSeries(@PathVariable Long id) {
		return seriesService.getBooksInSeries(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public SeriesResponse createSeries(@Valid @RequestBody SeriesRequest request) {
		return seriesService.createSeries(request);
	}

	@PutMapping("/{id}")
	public SeriesResponse updateSeries(@PathVariable Long id, @RequestBody UpdateSeriesRequest request) {
		return seriesService.updateSeries(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteSeries(@PathVariable Long id) {
		seriesService.deleteSeries(id);
	}
}
