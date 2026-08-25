package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.Series;
import com.ahead.newrelictest.medium.entity.SeriesStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SeriesRepository extends JpaRepository<Series, Long> {

	Optional<Series> findByName(String name);

	List<Series> findByNameContainingIgnoreCase(String name);

	List<Series> findByStatus(SeriesStatus status);

}
