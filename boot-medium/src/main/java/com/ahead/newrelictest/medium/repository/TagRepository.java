package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {

	Optional<Tag> findBySlug(String slug);

	Optional<Tag> findByName(String name);

	List<Tag> findByNameContainingIgnoreCase(String name);

	List<Tag> findTop20ByOrderByUsageCountDesc();

}
