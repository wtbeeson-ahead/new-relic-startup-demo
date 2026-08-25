package com.ahead.newrelictest.small.dto;

import com.ahead.newrelictest.small.entity.City;

public record CityResponse(
		Long id,
		String name,
		String country,
		String region,
		Double latitude,
		Double longitude,
		String timezone,
		Integer population
) {
	public static CityResponse from(City city) {
		return new CityResponse(
				city.getId(),
				city.getName(),
				city.getCountry(),
				city.getRegion(),
				city.getLatitude(),
				city.getLongitude(),
				city.getTimezone(),
				city.getPopulation()
		);
	}
}
