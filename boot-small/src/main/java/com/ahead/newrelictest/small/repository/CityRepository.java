package com.ahead.newrelictest.small.repository;

import com.ahead.newrelictest.small.entity.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CityRepository extends JpaRepository<City, Long> {

	Optional<City> findByNameIgnoreCase(String name);

	List<City> findByRegionIgnoreCase(String region);

	List<City> findByCountryIgnoreCase(String country);

	@Query("SELECT c FROM City c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%'))")
	List<City> searchByName(@Param("query") String query);

	@Query("SELECT c FROM City c WHERE " +
			"(6371 * acos(cos(radians(:lat)) * cos(radians(c.latitude)) * " +
			"cos(radians(c.longitude) - radians(:lon)) + sin(radians(:lat)) * " +
			"sin(radians(c.latitude)))) < :radiusKm " +
			"ORDER BY (6371 * acos(cos(radians(:lat)) * cos(radians(c.latitude)) * " +
			"cos(radians(c.longitude) - radians(:lon)) + sin(radians(:lat)) * " +
			"sin(radians(c.latitude))))")
	List<City> findNearbyCities(@Param("lat") Double latitude,
			@Param("lon") Double longitude,
			@Param("radiusKm") Double radiusKm);
}
