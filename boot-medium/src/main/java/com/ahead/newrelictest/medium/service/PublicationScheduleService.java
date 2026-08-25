package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.PublicationScheduleRequest;
import com.ahead.newrelictest.medium.dto.PublicationScheduleResponse;
import com.ahead.newrelictest.medium.entity.Book;
import com.ahead.newrelictest.medium.entity.PublicationSchedule;
import com.ahead.newrelictest.medium.entity.Publisher;
import com.ahead.newrelictest.medium.exception.PublisherNotFoundException;
import com.ahead.newrelictest.medium.repository.BookRepository;
import com.ahead.newrelictest.medium.repository.PublicationScheduleRepository;
import com.ahead.newrelictest.medium.repository.PublisherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class PublicationScheduleService {

	private final PublicationScheduleRepository publicationScheduleRepository;
	private final BookRepository bookRepository;
	private final PublisherRepository publisherRepository;

	public PublicationScheduleService(PublicationScheduleRepository publicationScheduleRepository,
									  BookRepository bookRepository,
									  PublisherRepository publisherRepository) {
		this.publicationScheduleRepository = publicationScheduleRepository;
		this.bookRepository = bookRepository;
		this.publisherRepository = publisherRepository;
	}

	@Transactional
	public PublicationScheduleResponse create(PublicationScheduleRequest request) {
		Book book = bookRepository.findById(request.bookId())
				.orElseThrow(() -> new NoSuchElementException("Book not found: " + request.bookId()));

		Publisher publisher = publisherRepository.findById(request.publisherId())
				.orElseThrow(() -> new PublisherNotFoundException("Publisher not found: " + request.publisherId()));

		PublicationSchedule schedule = new PublicationSchedule();
		schedule.setBook(book);
		schedule.setPublisher(publisher);
		schedule.setPlannedPublicationDate(request.plannedPublicationDate());
		schedule.setActualPublicationDate(request.actualPublicationDate());
		schedule.setFormat(request.format());
		schedule.setPrintRun(request.printRun());
		schedule.setTerritory(request.territory());
		schedule.setStatus(request.status() != null ? request.status() : "PLANNED");
		schedule.setNotes(request.notes());

		PublicationSchedule saved = publicationScheduleRepository.save(schedule);
		return PublicationScheduleResponse.from(saved);
	}

	@Transactional
	public PublicationScheduleResponse update(Long id, PublicationScheduleRequest request) {
		PublicationSchedule schedule = publicationScheduleRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Publication schedule not found: " + id));

		if (request.plannedPublicationDate() != null) {
			schedule.setPlannedPublicationDate(request.plannedPublicationDate());
		}
		if (request.actualPublicationDate() != null) {
			schedule.setActualPublicationDate(request.actualPublicationDate());
		}
		if (request.format() != null) {
			schedule.setFormat(request.format());
		}
		if (request.printRun() != null) {
			schedule.setPrintRun(request.printRun());
		}
		if (request.territory() != null) {
			schedule.setTerritory(request.territory());
		}
		if (request.status() != null) {
			schedule.setStatus(request.status());
		}
		if (request.notes() != null) {
			schedule.setNotes(request.notes());
		}

		PublicationSchedule updated = publicationScheduleRepository.save(schedule);
		return PublicationScheduleResponse.from(updated);
	}

	public PublicationScheduleResponse findById(Long id) {
		PublicationSchedule schedule = publicationScheduleRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Publication schedule not found: " + id));
		return PublicationScheduleResponse.from(schedule);
	}

	public List<PublicationScheduleResponse> findByBook(Long bookId) {
		return publicationScheduleRepository.findByBookId(bookId).stream()
				.map(PublicationScheduleResponse::from)
				.collect(Collectors.toList());
	}

	public List<PublicationScheduleResponse> findByPublisher(Long publisherId) {
		return publicationScheduleRepository.findByPublisherId(publisherId).stream()
				.map(PublicationScheduleResponse::from)
				.collect(Collectors.toList());
	}

	@Transactional
	public void updateStatus(Long id, String status) {
		PublicationSchedule schedule = publicationScheduleRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Publication schedule not found: " + id));
		schedule.setStatus(status);
		publicationScheduleRepository.save(schedule);
	}

	@Transactional
	public void recordActualPublication(Long id, LocalDate date) {
		PublicationSchedule schedule = publicationScheduleRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Publication schedule not found: " + id));
		schedule.setActualPublicationDate(date);
		schedule.setStatus("PUBLISHED");
		publicationScheduleRepository.save(schedule);
	}

	public List<PublicationScheduleResponse> getUpcomingPublications(int daysAhead) {
		LocalDate today = LocalDate.now();
		LocalDate futureDate = today.plusDays(daysAhead);
		return publicationScheduleRepository.findByPlannedPublicationDateBetween(today, futureDate).stream()
				.map(PublicationScheduleResponse::from)
				.collect(Collectors.toList());
	}

	@Transactional
	public void delete(Long id) {
		PublicationSchedule schedule = publicationScheduleRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Publication schedule not found: " + id));
		publicationScheduleRepository.delete(schedule);
	}
}
