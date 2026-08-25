package com.ahead.newrelictest.small.config;

import com.ahead.newrelictest.small.entity.City;
import com.ahead.newrelictest.small.entity.WeatherReading;
import com.ahead.newrelictest.small.repository.CityRepository;
import com.ahead.newrelictest.small.repository.WeatherReadingRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Random;

@Component
public class DataSeeder implements CommandLineRunner {

	private final CityRepository cityRepository;
	private final WeatherReadingRepository weatherReadingRepository;
	private final Random random = new Random();

	public DataSeeder(CityRepository cityRepository, WeatherReadingRepository weatherReadingRepository) {
		this.cityRepository = cityRepository;
		this.weatherReadingRepository = weatherReadingRepository;
	}

	@Override
	public void run(String... args) {
		if (cityRepository.count() > 0) {
			return;
		}

		List<City> cities = createCities();
		cityRepository.saveAll(cities);

		for (City city : cities) {
			weatherReadingRepository.save(generateWeatherReading(city));
		}
	}

	private List<City> createCities() {
		return List.of(
				new City("New York", "USA", "North America", 40.7128, -74.0060, "America/New_York", 8336817),
				new City("Los Angeles", "USA", "North America", 34.0522, -118.2437, "America/Los_Angeles", 3979576),
				new City("Chicago", "USA", "North America", 41.8781, -87.6298, "America/Chicago", 2693976),
				new City("Houston", "USA", "North America", 29.7604, -95.3698, "America/Chicago", 2320268),
				new City("Miami", "USA", "North America", 25.7617, -80.1918, "America/New_York", 467963),
				new City("London", "UK", "Europe", 51.5074, -0.1278, "Europe/London", 8982000),
				new City("Paris", "France", "Europe", 48.8566, 2.3522, "Europe/Paris", 2161000),
				new City("Berlin", "Germany", "Europe", 52.5200, 13.4050, "Europe/Berlin", 3645000),
				new City("Madrid", "Spain", "Europe", 40.4168, -3.7038, "Europe/Madrid", 3223000),
				new City("Rome", "Italy", "Europe", 41.9028, 12.4964, "Europe/Rome", 2873000),
				new City("Tokyo", "Japan", "Asia", 35.6762, 139.6503, "Asia/Tokyo", 13960000),
				new City("Beijing", "China", "Asia", 39.9042, 116.4074, "Asia/Shanghai", 21540000),
				new City("Shanghai", "China", "Asia", 31.2304, 121.4737, "Asia/Shanghai", 27058000),
				new City("Mumbai", "India", "Asia", 19.0760, 72.8777, "Asia/Kolkata", 20411000),
				new City("Delhi", "India", "Asia", 28.7041, 77.1025, "Asia/Kolkata", 31400000),
				new City("Seoul", "South Korea", "Asia", 37.5665, 126.9780, "Asia/Seoul", 9776000),
				new City("Bangkok", "Thailand", "Asia", 13.7563, 100.5018, "Asia/Bangkok", 10539000),
				new City("Singapore", "Singapore", "Asia", 1.3521, 103.8198, "Asia/Singapore", 5686000),
				new City("Sydney", "Australia", "Oceania", -33.8688, 151.2093, "Australia/Sydney", 5312000),
				new City("Melbourne", "Australia", "Oceania", -37.8136, 144.9631, "Australia/Melbourne", 5078000),
				new City("Auckland", "New Zealand", "Oceania", -36.8485, 174.7633, "Pacific/Auckland", 1657000),
				new City("São Paulo", "Brazil", "South America", -23.5505, -46.6333, "America/Sao_Paulo", 12325000),
				new City("Rio de Janeiro", "Brazil", "South America", -22.9068, -43.1729, "America/Sao_Paulo", 6748000),
				new City("Buenos Aires", "Argentina", "South America", -34.6037, -58.3816, "America/Argentina/Buenos_Aires", 3075000),
				new City("Lima", "Peru", "South America", -12.0464, -77.0428, "America/Lima", 9752000),
				new City("Bogotá", "Colombia", "South America", 4.7110, -74.0721, "America/Bogota", 7413000),
				new City("Cairo", "Egypt", "Africa", 30.0444, 31.2357, "Africa/Cairo", 20901000),
				new City("Lagos", "Nigeria", "Africa", 6.5244, 3.3792, "Africa/Lagos", 14368000),
				new City("Johannesburg", "South Africa", "Africa", -26.2041, 28.0473, "Africa/Johannesburg", 5635000),
				new City("Nairobi", "Kenya", "Africa", -1.2864, 36.8172, "Africa/Nairobi", 4397000),
				new City("Toronto", "Canada", "North America", 43.6532, -79.3832, "America/Toronto", 2930000),
				new City("Vancouver", "Canada", "North America", 49.2827, -123.1207, "America/Vancouver", 675000),
				new City("Mexico City", "Mexico", "North America", 19.4326, -99.1332, "America/Mexico_City", 9209000),
				new City("Dubai", "UAE", "Asia", 25.2048, 55.2708, "Asia/Dubai", 3411000),
				new City("Istanbul", "Turkey", "Europe", 41.0082, 28.9784, "Europe/Istanbul", 15462000),
				new City("Moscow", "Russia", "Europe", 55.7558, 37.6173, "Europe/Moscow", 12506000),
				new City("Amsterdam", "Netherlands", "Europe", 52.3676, 4.9041, "Europe/Amsterdam", 872000),
				new City("Stockholm", "Sweden", "Europe", 59.3293, 18.0686, "Europe/Stockholm", 975000),
				new City("Copenhagen", "Denmark", "Europe", 55.6761, 12.5683, "Europe/Copenhagen", 794000),
				new City("Vienna", "Austria", "Europe", 48.2082, 16.3738, "Europe/Vienna", 1911000),
				new City("Prague", "Czech Republic", "Europe", 50.0755, 14.4378, "Europe/Prague", 1309000),
				new City("Warsaw", "Poland", "Europe", 52.2297, 21.0122, "Europe/Warsaw", 1790000),
				new City("Athens", "Greece", "Europe", 37.9838, 23.7275, "Europe/Athens", 664000),
				new City("Lisbon", "Portugal", "Europe", 38.7223, -9.1393, "Europe/Lisbon", 505000),
				new City("Brussels", "Belgium", "Europe", 50.8503, 4.3517, "Europe/Brussels", 1209000),
				new City("Zurich", "Switzerland", "Europe", 47.3769, 8.5417, "Europe/Zurich", 421000),
				new City("Oslo", "Norway", "Europe", 59.9139, 10.7522, "Europe/Oslo", 697000),
				new City("Helsinki", "Finland", "Europe", 60.1699, 24.9384, "Europe/Helsinki", 656000),
				new City("Dublin", "Ireland", "Europe", 53.3498, -6.2603, "Europe/Dublin", 555000),
				new City("Edinburgh", "UK", "Europe", 55.9533, -3.1883, "Europe/London", 524000)
		);
	}

	private WeatherReading generateWeatherReading(City city) {
		double baseTemp = getBaseTemperature(city.getLatitude());
		double temp = baseTemp + (random.nextDouble() * 10 - 5);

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

		return new WeatherReading(
				city,
				Math.round(temp * 10.0) / 10.0,
				40 + random.nextInt(50),
				1000.0 + random.nextDouble() * 30,
				random.nextDouble() * 30,
				random.nextInt(360),
				conditions[conditionIndex],
				descriptions[conditionIndex],
				Instant.now()
		);
	}

	private double getBaseTemperature(double latitude) {
		double absLat = Math.abs(latitude);
		if (absLat < 23.5) {
			return 28.0;
		} else if (absLat < 45) {
			return 18.0;
		} else if (absLat < 60) {
			return 8.0;
		} else {
			return -2.0;
		}
	}
}
