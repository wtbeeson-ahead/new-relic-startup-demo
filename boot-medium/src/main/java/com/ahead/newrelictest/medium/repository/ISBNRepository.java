package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.ISBN;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ISBNRepository extends JpaRepository<ISBN, Long> {
	Optional<ISBN> findByIsbn(String isbn);
	List<ISBN> findByBookId(Long bookId);
	List<ISBN> findByPublisherId(Long publisherId);
	boolean existsByIsbn(String isbn);
}
