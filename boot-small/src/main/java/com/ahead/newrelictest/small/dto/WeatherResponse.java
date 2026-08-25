package com.ahead.newrelictest.small.dto;

import com.ahead.newrelictest.small.entity.WeatherReading;

import java.time.Instant;

public record WeatherResponse(
		Long id,
		CityResponse city,
		Double temperatureCelsius,
		Double temperatureFahrenheit,
		Integer humidity,
		Double pressureHpa,
		Double windSpeedKmh,
		Integer windDirectionDegrees,
		String conditions,
		String description,
		Instant timestamp
) {
	public static WeatherResponse from(WeatherReading reading) {
		double fahrenheit = (reading.getTemperatureCelsius() * 9.0 / 5.0) + 32.0;
		return new WeatherResponse(
				reading.getId(),
				CityResponse.from(reading.getCity()),
				reading.getTemperatureCelsius(),
				Math.round(fahrenheit * 10.0) / 10.0,
				reading.getHumidity(),
				reading.getPressureHpa(),
				reading.getWindSpeedKmh(),
				reading.getWindDirectionDegrees(),
				reading.getConditions(),
				reading.getDescription(),
				reading.getTimestamp()
		);
	}
}
