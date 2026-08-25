package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.BookMetadataRequest;
import com.ahead.newrelictest.medium.dto.BookMetadataResponse;
import com.ahead.newrelictest.medium.dto.UpdateBookMetadataRequest;
import com.ahead.newrelictest.medium.entity.Book;
import com.ahead.newrelictest.medium.entity.BookMetadata;
import com.ahead.newrelictest.medium.repository.BookMetadataRepository;
import com.ahead.newrelictest.medium.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
public class BookMetadataService {

	private final BookMetadataRepository bookMetadataRepository;
	private final BookRepository bookRepository;

	public BookMetadataService(BookMetadataRepository bookMetadataRepository, BookRepository bookRepository) {
		this.bookMetadataRepository = bookMetadataRepository;
		this.bookRepository = bookRepository;
	}

	@Transactional
	public BookMetadataResponse createOrUpdateMetadata(Long bookId, BookMetadataRequest request) {
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));

		BookMetadata metadata = bookMetadataRepository.findByBookId(bookId)
				.orElseGet(() -> {
					BookMetadata newMetadata = new BookMetadata();
					newMetadata.setBook(book);
					return newMetadata;
				});

		metadata.setShortDescription(request.shortDescription());
		metadata.setLongDescription(request.longDescription());
		metadata.setTableOfContents(request.tableOfContents());
		metadata.setExcerpt(request.excerpt());
		metadata.setCoverImageUrl(request.coverImageUrl());
		metadata.setBackCoverText(request.backCoverText());
		metadata.setTargetAudience(request.targetAudience());
		metadata.setReadingLevel(request.readingLevel());

		return BookMetadataResponse.from(bookMetadataRepository.save(metadata));
	}

	@Transactional
	public BookMetadataResponse updateMetadata(Long bookId, UpdateBookMetadataRequest request) {
		BookMetadata metadata = bookMetadataRepository.findByBookId(bookId)
				.orElseThrow(() -> new NoSuchElementException("Metadata not found for book: " + bookId));

		if (request.shortDescription() != null) {
			metadata.setShortDescription(request.shortDescription());
		}

		if (request.longDescription() != null) {
			metadata.setLongDescription(request.longDescription());
		}

		if (request.tableOfContents() != null) {
			metadata.setTableOfContents(request.tableOfContents());
		}

		if (request.excerpt() != null) {
			metadata.setExcerpt(request.excerpt());
		}

		if (request.coverImageUrl() != null) {
			metadata.setCoverImageUrl(request.coverImageUrl());
		}

		if (request.backCoverText() != null) {
			metadata.setBackCoverText(request.backCoverText());
		}

		if (request.targetAudience() != null) {
			metadata.setTargetAudience(request.targetAudience());
		}

		if (request.readingLevel() != null) {
			metadata.setReadingLevel(request.readingLevel());
		}

		return BookMetadataResponse.from(bookMetadataRepository.save(metadata));
	}

	public BookMetadataResponse getMetadata(Long bookId) {
		BookMetadata metadata = bookMetadataRepository.findByBookId(bookId)
				.orElseThrow(() -> new NoSuchElementException("Metadata not found for book: " + bookId));
		return BookMetadataResponse.from(metadata);
	}

	@Transactional
	public void deleteMetadata(Long bookId) {
		bookMetadataRepository.deleteByBookId(bookId);
	}
}
