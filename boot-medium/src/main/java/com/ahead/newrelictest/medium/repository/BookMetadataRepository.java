package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.BookMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookMetadataRepository extends JpaRepository<BookMetadata, Long> {

	Optional<BookMetadata> findByBookId(Long bookId);

	void deleteByBookId(Long bookId);

}
