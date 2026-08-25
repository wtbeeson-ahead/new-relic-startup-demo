package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.BookEdition;
import com.ahead.newrelictest.medium.entity.EditionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookEditionRepository extends JpaRepository<BookEdition, Long> {

	List<BookEdition> findByBookId(Long bookId);

	Optional<BookEdition> findByIsbn13(String isbn13);

	Optional<BookEdition> findByIsbn10(String isbn10);

	List<BookEdition> findByEditionType(EditionType editionType);

	List<BookEdition> findBySeriesIdOrderByVolumeNumber(Long seriesId);

}
