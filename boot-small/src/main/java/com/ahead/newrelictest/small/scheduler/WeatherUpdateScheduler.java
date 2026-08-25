package com.ahead.newrelictest.small.scheduler;

import com.ahead.newrelictest.small.entity.City;
import com.ahead.newrelictest.small.entity.WeatherReading;
import com.ahead.newrelictest.small.repository.CityRepository;
import com.ahead.newrelictest.small.repository.WeatherReadingRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Random;

@Component
public class WeatherUpdateScheduler {

	private final CityRepository cityRepository;
	private final WeatherReadingRepository weatherReadingRepository;
	private final Random random = new Random();

	public WeatherUpdateScheduler(CityRepository cityRepository, WeatherReadingRepository weatherReadingRepository) {
		this.cityRepository = cityRepository;
		this.weatherReadingRepository = weatherReadingRepository;
	}

	@Scheduled(fixedRate = 300000)
	@CacheEvict(value = {"weatherByCity", "weatherByCoordinates", "weatherByRegion"}, allEntries = true)
	public void updateWeatherData() {
		List<City> cities = cityRepository.findAll();

		for (City city : cities) {
			WeatherReading reading = weatherReadingRepository.findLatestByCity(city)
					.orElse(null);

			if (reading != null) {
				double tempChange = (random.nextDouble() * 4) - 2;
				double newTemp = reading.getTemperatureCelsius() + tempChange;
				newTemp = Math.max(-30, Math.min(45, newTemp));

				String[] conditions = {"Clear", "Cloudy", "Partly Cloudy", "Rainy", "Sunny", "Overcast"};
				String[] descriptions = {
						"Clear skies throughout the day",
						"Scattered clouds with mild temperatures",
						"Overcast with chance of rain",
						"Sunny and warm",
						"Light rain expected",
						"Partly cloudy with gentle breeze"
				};

				int conditionIndex = random.nextInt(conditions.length);

				WeatherReading newReading = new WeatherReading(
						city,
						Math.round(newTemp * 10.0) / 10.0,
						Math.max(20, Math.min(95, reading.getHumidity() + random.nextInt(21) - 10)),
						Math.max(980.0, Math.min(1030.0, reading.getPressureHpa() + random.nextDouble() * 4 - 2)),
						Math.max(0, reading.getWindSpeedKmh() + random.nextDouble() * 10 - 5),
						random.nextInt(360),
						conditions[conditionIndex],
						descriptions[conditionIndex],
						Instant.now()
				);

				weatherReadingRepository.save(newReading);
			}
		}
	}
}
