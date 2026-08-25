package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.AuthorRequest;
import com.ahead.newrelictest.medium.entity.Author;
import com.ahead.newrelictest.medium.repository.AuthorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class AuthorService {

	private final AuthorRepository authorRepository;

	public AuthorService(AuthorRepository authorRepository) {
		this.authorRepository = authorRepository;
	}

	public List<Author> findAll() {
		return authorRepository.findAll();
	}

	public Author findById(Long id) {
		return authorRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Author not found: " + id));
	}

	public Author create(AuthorRequest request) {
		Author author = new Author();
		author.setName(request.name());
		author.setCountry(request.country());
		return authorRepository.save(author);
	}

	public void delete(Long id) {
		authorRepository.deleteById(id);
	}

}
