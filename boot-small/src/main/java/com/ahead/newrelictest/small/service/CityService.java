package com.ahead.newrelictest.small.service;

import com.ahead.newrelictest.small.dto.CityResponse;
import com.ahead.newrelictest.small.repository.CityRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CityService {

	private final CityRepository cityRepository;

	public CityService(CityRepository cityRepository) {
		this.cityRepository = cityRepository;
	}

	@Cacheable("allCities")
	public List<CityResponse> getAllCities() {
		return cityRepository.findAll().stream()
				.map(CityResponse::from)
				.collect(Collectors.toList());
	}

	@Cacheable(value = "citiesByRegion", key = "#region")
	public List<CityResponse> getCitiesByRegion(String region) {
		return cityRepository.findByRegionIgnoreCase(region).stream()
				.map(CityResponse::from)
				.collect(Collectors.toList());
	}

	@Cacheable(value = "citySearch", key = "#query")
	public List<CityResponse> searchCities(String query) {
		return cityRepository.searchByName(query).stream()
				.map(CityResponse::from)
				.collect(Collectors.toList());
	}
}
