package com.ahead.newrelictest.small.service;

import com.ahead.newrelictest.small.dto.WeatherResponse;
import com.ahead.newrelictest.small.entity.City;
import com.ahead.newrelictest.small.entity.WeatherReading;
import com.ahead.newrelictest.small.repository.CityRepository;
import com.ahead.newrelictest.small.repository.WeatherReadingRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class WeatherService {

	private final CityRepository cityRepository;
	private final WeatherReadingRepository weatherReadingRepository;

	public WeatherService(CityRepository cityRepository, WeatherReadingRepository weatherReadingRepository) {
		this.cityRepository = cityRepository;
		this.weatherReadingRepository = weatherReadingRepository;
	}

	@Cacheable(value = "weatherByCity", key = "#cityName")
	public WeatherResponse getWeatherByCity(String cityName) {
		City city = cityRepository.findByNameIgnoreCase(cityName)
				.orElseThrow(() -> new NoSuchElementException("City not found: " + cityName));

		WeatherReading reading = weatherReadingRepository.findLatestByCity(city)
				.orElseThrow(() -> new NoSuchElementException("No weather data available for: " + cityName));

		return WeatherResponse.from(reading);
	}

	@Cacheable(value = "weatherByCoordinates", key = "#latitude + ',' + #longitude")
	public WeatherResponse getWeatherByCoordinates(Double latitude, Double longitude) {
		List<City> nearbyCities = cityRepository.findNearbyCities(latitude, longitude, 50.0);

		if (nearbyCities.isEmpty()) {
			throw new NoSuchElementException("No cities found near coordinates: " + latitude + "," + longitude);
		}

		City nearestCity = nearbyCities.get(0);
		WeatherReading reading = weatherReadingRepository.findLatestByCity(nearestCity)
				.orElseThrow(() -> new NoSuchElementException("No weather data available for nearest city"));

		return WeatherResponse.from(reading);
	}

	@Cacheable(value = "weatherByRegion", key = "#region")
	public List<WeatherResponse> getWeatherByRegion(String region) {
		List<WeatherReading> readings = weatherReadingRepository.findLatestByRegion(region);

		if (readings.isEmpty()) {
			throw new NoSuchElementException("No weather data available for region: " + region);
		}

		return readings.stream()
				.map(WeatherResponse::from)
				.collect(Collectors.toList());
	}
}
