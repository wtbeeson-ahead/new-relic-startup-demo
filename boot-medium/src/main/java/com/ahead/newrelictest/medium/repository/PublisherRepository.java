package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.Publisher;
import com.ahead.newrelictest.medium.entity.PublisherStatus;
import com.ahead.newrelictest.medium.entity.PublisherType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PublisherRepository extends JpaRepository<Publisher, Long> {
	Optional<Publisher> findByPublisherId(String publisherId);
	List<Publisher> findByNameContainingIgnoreCase(String name);
	List<Publisher> findByStatus(PublisherStatus status);
	List<Publisher> findByType(PublisherType type);
	List<Publisher> findByCountry(String country);
}
