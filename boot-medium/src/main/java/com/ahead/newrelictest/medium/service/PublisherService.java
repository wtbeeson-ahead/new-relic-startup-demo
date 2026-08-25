package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.PublisherRequest;
import com.ahead.newrelictest.medium.dto.PublisherResponse;
import com.ahead.newrelictest.medium.dto.PublisherSearchRequest;
import com.ahead.newrelictest.medium.dto.UpdatePublisherRequest;
import com.ahead.newrelictest.medium.entity.Publisher;
import com.ahead.newrelictest.medium.entity.PublisherStatus;
import com.ahead.newrelictest.medium.exception.PublisherNotFoundException;
import com.ahead.newrelictest.medium.repository.PublisherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PublisherService {

	private final PublisherRepository publisherRepository;

	public PublisherService(PublisherRepository publisherRepository) {
		this.publisherRepository = publisherRepository;
	}

	public List<PublisherResponse> findAll() {
		return publisherRepository.findAll().stream()
				.map(PublisherResponse::from)
				.collect(Collectors.toList());
	}

	public PublisherResponse findById(Long id) {
		Publisher publisher = publisherRepository.findById(id)
				.orElseThrow(() -> new PublisherNotFoundException("Publisher not found: " + id));
		return PublisherResponse.from(publisher);
	}

	public PublisherResponse findByPublisherId(String publisherId) {
		Publisher publisher = publisherRepository.findByPublisherId(publisherId)
				.orElseThrow(() -> new PublisherNotFoundException("Publisher not found: " + publisherId));
		return PublisherResponse.from(publisher);
	}

	@Transactional
	public PublisherResponse create(PublisherRequest request) {
		Publisher publisher = new Publisher();
		publisher.setName(request.name());
		publisher.setLegalName(request.legalName());
		publisher.setType(request.type());
		publisher.setFoundedYear(request.foundedYear());
		publisher.setCountry(request.country());
		publisher.setWebsite(request.website());
		publisher.setEmail(request.email());
		publisher.setPhone(request.phone());
		publisher.setAddress(request.address());
		publisher.setCity(request.city());
		publisher.setState(request.state());
		publisher.setPostalCode(request.postalCode());
		publisher.setTaxId(request.taxId());
		publisher.setNotes(request.notes());

		Publisher saved = publisherRepository.save(publisher);
		return PublisherResponse.from(saved);
	}

	@Transactional
	public PublisherResponse update(Long id, UpdatePublisherRequest request) {
		Publisher publisher = publisherRepository.findById(id)
				.orElseThrow(() -> new PublisherNotFoundException("Publisher not found: " + id));

		if (request.name() != null) {
			publisher.setName(request.name());
		}
		if (request.legalName() != null) {
			publisher.setLegalName(request.legalName());
		}
		if (request.type() != null) {
			publisher.setType(request.type());
		}
		if (request.status() != null) {
			publisher.setStatus(request.status());
		}
		if (request.foundedYear() != null) {
			publisher.setFoundedYear(request.foundedYear());
		}
		if (request.country() != null) {
			publisher.setCountry(request.country());
		}
		if (request.website() != null) {
			publisher.setWebsite(request.website());
		}
		if (request.email() != null) {
			publisher.setEmail(request.email());
		}
		if (request.phone() != null) {
			publisher.setPhone(request.phone());
		}
		if (request.address() != null) {
			publisher.setAddress(request.address());
		}
		if (request.city() != null) {
			publisher.setCity(request.city());
		}
		if (request.state() != null) {
			publisher.setState(request.state());
		}
		if (request.postalCode() != null) {
			publisher.setPostalCode(request.postalCode());
		}
		if (request.taxId() != null) {
			publisher.setTaxId(request.taxId());
		}
		if (request.notes() != null) {
			publisher.setNotes(request.notes());
		}

		Publisher updated = publisherRepository.save(publisher);
		return PublisherResponse.from(updated);
	}

	@Transactional
	public void delete(Long id) {
		Publisher publisher = publisherRepository.findById(id)
				.orElseThrow(() -> new PublisherNotFoundException("Publisher not found: " + id));
		publisher.setStatus(PublisherStatus.INACTIVE);
		publisherRepository.save(publisher);
	}

	public List<PublisherResponse> search(PublisherSearchRequest request) {
		List<Publisher> publishers = new ArrayList<>();

		if (request.name() != null) {
			publishers = publisherRepository.findByNameContainingIgnoreCase(request.name());
		} else if (request.status() != null) {
			publishers = publisherRepository.findByStatus(request.status());
		} else if (request.type() != null) {
			publishers = publisherRepository.findByType(request.type());
		} else if (request.country() != null) {
			publishers = publisherRepository.findByCountry(request.country());
		} else {
			publishers = publisherRepository.findAll();
		}

		return publishers.stream()
				.map(PublisherResponse::from)
				.collect(Collectors.toList());
	}
}
