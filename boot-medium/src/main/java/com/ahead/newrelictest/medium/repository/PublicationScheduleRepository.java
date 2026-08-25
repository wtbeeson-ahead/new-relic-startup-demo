package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.PublicationSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface PublicationScheduleRepository extends JpaRepository<PublicationSchedule, Long> {
	List<PublicationSchedule> findByBookId(Long bookId);
	List<PublicationSchedule> findByPublisherId(Long publisherId);
	List<PublicationSchedule> findByStatus(String status);
	List<PublicationSchedule> findByPlannedPublicationDateBetween(LocalDate start, LocalDate end);
}
