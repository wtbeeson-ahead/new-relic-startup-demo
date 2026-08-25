package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.BookEditionSummaryResponse;
import com.ahead.newrelictest.medium.dto.SeriesRequest;
import com.ahead.newrelictest.medium.dto.SeriesResponse;
import com.ahead.newrelictest.medium.dto.UpdateSeriesRequest;
import com.ahead.newrelictest.medium.entity.Series;
import com.ahead.newrelictest.medium.exception.SeriesNotFoundException;
import com.ahead.newrelictest.medium.repository.SeriesRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SeriesService {

	private final SeriesRepository seriesRepository;

	public SeriesService(SeriesRepository seriesRepository) {
		this.seriesRepository = seriesRepository;
	}

	@Transactional
	public SeriesResponse createSeries(SeriesRequest request) {
		if (seriesRepository.findByName(request.name()).isPresent()) {
			throw new IllegalArgumentException("Series with name '" + request.name() + "' already exists");
		}

		Series series = new Series();
		series.setName(request.name());
		series.setDescription(request.description());
		series.setTotalVolumes(request.totalVolumes());
		series.setStatus(request.status());

		return SeriesResponse.from(seriesRepository.save(series));
	}

	@Transactional
	public SeriesResponse updateSeries(Long id, UpdateSeriesRequest request) {
		Series series = seriesRepository.findById(id)
				.orElseThrow(() -> new SeriesNotFoundException("Series not found: " + id));

		if (request.name() != null) {
			seriesRepository.findByName(request.name()).ifPresent(existing -> {
				if (!existing.getId().equals(id)) {
					throw new IllegalArgumentException("Series with name '" + request.name() + "' already exists");
				}
			});
			series.setName(request.name());
		}

		if (request.description() != null) {
			series.setDescription(request.description());
		}

		if (request.totalVolumes() != null) {
			series.setTotalVolumes(request.totalVolumes());
		}

		if (request.status() != null) {
			series.setStatus(request.status());
		}

		return SeriesResponse.from(seriesRepository.save(series));
	}

	@Transactional
	public void deleteSeries(Long id) {
		Series series = seriesRepository.findById(id)
				.orElseThrow(() -> new SeriesNotFoundException("Series not found: " + id));
		seriesRepository.delete(series);
	}

	public SeriesResponse getSeries(Long id) {
		Series series = seriesRepository.findById(id)
				.orElseThrow(() -> new SeriesNotFoundException("Series not found: " + id));
		return SeriesResponse.from(series);
	}

	public List<SeriesResponse> getAllSeries() {
		return seriesRepository.findAll().stream()
				.map(SeriesResponse::from)
				.collect(Collectors.toList());
	}

	public List<SeriesResponse> searchSeries(String query) {
		return seriesRepository.findByNameContainingIgnoreCase(query).stream()
				.map(SeriesResponse::from)
				.collect(Collectors.toList());
	}

	public List<BookEditionSummaryResponse> getBooksInSeries(Long seriesId) {
		Series series = seriesRepository.findById(seriesId)
				.orElseThrow(() -> new SeriesNotFoundException("Series not found: " + seriesId));
		return series.getEditions().stream()
				.sorted((e1, e2) -> {
					if (e1.getVolumeNumber() == null) return 1;
					if (e2.getVolumeNumber() == null) return -1;
					return e1.getVolumeNumber().compareTo(e2.getVolumeNumber());
				})
				.map(BookEditionSummaryResponse::from)
				.collect(Collectors.toList());
	}
}
