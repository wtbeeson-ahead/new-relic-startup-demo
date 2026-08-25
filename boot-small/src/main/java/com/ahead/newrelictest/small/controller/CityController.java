package com.ahead.newrelictest.small.controller;

import com.ahead.newrelictest.small.dto.CityResponse;
import com.ahead.newrelictest.small.service.CityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cities")
public class CityController {

	private final CityService cityService;

	public CityController(CityService cityService) {
		this.cityService = cityService;
	}

	@GetMapping
	public List<CityResponse> getAllCities() {
		return cityService.getAllCities();
	}

	@GetMapping("/region/{region}")
	public List<CityResponse> getCitiesByRegion(@PathVariable String region) {
		return cityService.getCitiesByRegion(region);
	}

	@GetMapping("/search")
	public List<CityResponse> searchCities(@RequestParam String q) {
		return cityService.searchCities(q);
	}
}
