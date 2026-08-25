package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorRepository extends JpaRepository<Author, Long> {
}
