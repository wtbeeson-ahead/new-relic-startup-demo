package com.ahead.newrelictest.small.controller;

import com.ahead.newrelictest.small.dto.WeatherResponse;
import com.ahead.newrelictest.small.service.WeatherService;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/weather")
@Validated
public class WeatherController {

	private final WeatherService weatherService;

	public WeatherController(WeatherService weatherService) {
		this.weatherService = weatherService;
	}

	@GetMapping("/city/{cityName}")
	public WeatherResponse getWeatherByCity(@PathVariable @NotBlank String cityName) {
		return weatherService.getWeatherByCity(cityName);
	}

	@GetMapping("/coordinates")
	public WeatherResponse getWeatherByCoordinates(
			@RequestParam @DecimalMin("-90.0") @DecimalMax("90.0") Double lat,
			@RequestParam @DecimalMin("-180.0") @DecimalMax("180.0") Double lon) {
		return weatherService.getWeatherByCoordinates(lat, lon);
	}

	@GetMapping("/region/{region}")
	public List<WeatherResponse> getWeatherByRegion(@PathVariable @NotBlank String region) {
		return weatherService.getWeatherByRegion(region);
	}
}
