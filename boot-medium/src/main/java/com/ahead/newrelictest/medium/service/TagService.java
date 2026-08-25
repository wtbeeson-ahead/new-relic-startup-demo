package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.TagRequest;
import com.ahead.newrelictest.medium.dto.TagResponse;
import com.ahead.newrelictest.medium.dto.UpdateTagRequest;
import com.ahead.newrelictest.medium.entity.Book;
import com.ahead.newrelictest.medium.entity.Tag;
import com.ahead.newrelictest.medium.exception.TagNotFoundException;
import com.ahead.newrelictest.medium.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TagService {

	private final TagRepository tagRepository;

	public TagService(TagRepository tagRepository) {
		this.tagRepository = tagRepository;
	}

	@Transactional
	public TagResponse createTag(TagRequest request) {
		if (tagRepository.findBySlug(request.slug()).isPresent()) {
			throw new IllegalArgumentException("Tag with slug '" + request.slug() + "' already exists");
		}

		if (tagRepository.findByName(request.name()).isPresent()) {
			throw new IllegalArgumentException("Tag with name '" + request.name() + "' already exists");
		}

		Tag tag = new Tag();
		tag.setName(request.name());
		tag.setDescription(request.description());
		tag.setSlug(request.slug());

		return TagResponse.from(tagRepository.save(tag));
	}

	@Transactional
	public TagResponse updateTag(Long id, UpdateTagRequest request) {
		Tag tag = tagRepository.findById(id)
				.orElseThrow(() -> new TagNotFoundException("Tag not found: " + id));

		if (request.name() != null) {
			tagRepository.findByName(request.name()).ifPresent(existing -> {
				if (!existing.getId().equals(id)) {
					throw new IllegalArgumentException("Tag with name '" + request.name() + "' already exists");
				}
			});
			tag.setName(request.name());
		}

		if (request.description() != null) {
			tag.setDescription(request.description());
		}

		if (request.slug() != null) {
			tagRepository.findBySlug(request.slug()).ifPresent(existing -> {
				if (!existing.getId().equals(id)) {
					throw new IllegalArgumentException("Tag with slug '" + request.slug() + "' already exists");
				}
			});
			tag.setSlug(request.slug());
		}

		return TagResponse.from(tagRepository.save(tag));
	}

	@Transactional
	public void deleteTag(Long id) {
		Tag tag = tagRepository.findById(id)
				.orElseThrow(() -> new TagNotFoundException("Tag not found: " + id));
		tagRepository.delete(tag);
	}

	public TagResponse getTag(Long id) {
		Tag tag = tagRepository.findById(id)
				.orElseThrow(() -> new TagNotFoundException("Tag not found: " + id));
		return TagResponse.from(tag);
	}

	public List<TagResponse> getAllTags() {
		return tagRepository.findAll().stream()
				.map(TagResponse::from)
				.collect(Collectors.toList());
	}

	public List<TagResponse> getPopularTags(int limit) {
		return tagRepository.findTop20ByOrderByUsageCountDesc().stream()
				.limit(limit)
				.map(TagResponse::from)
				.collect(Collectors.toList());
	}

	public List<TagResponse> searchTags(String query) {
		return tagRepository.findByNameContainingIgnoreCase(query).stream()
				.map(TagResponse::from)
				.collect(Collectors.toList());
	}

	public List<Book> getBooksWithTag(Long tagId) {
		Tag tag = tagRepository.findById(tagId)
				.orElseThrow(() -> new TagNotFoundException("Tag not found: " + tagId));
		return tag.getBooks();
	}
}
