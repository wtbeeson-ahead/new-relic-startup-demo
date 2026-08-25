package com.ahead.newrelictest.small.repository;

import com.ahead.newrelictest.small.entity.City;
import com.ahead.newrelictest.small.entity.WeatherReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WeatherReadingRepository extends JpaRepository<WeatherReading, Long> {

	@Query("SELECT w FROM WeatherReading w WHERE w.city = :city ORDER BY w.timestamp DESC LIMIT 1")
	Optional<WeatherReading> findLatestByCity(@Param("city") City city);

	@Query("SELECT w FROM WeatherReading w WHERE w.city.region = :region AND w.id IN " +
			"(SELECT MAX(w2.id) FROM WeatherReading w2 WHERE w2.city.region = :region GROUP BY w2.city.id)")
	List<WeatherReading> findLatestByRegion(@Param("region") String region);

	List<WeatherReading> findByCityOrderByTimestampDesc(City city);
}
