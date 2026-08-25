package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.EmailLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmailLogRepository extends JpaRepository<EmailLog, Long> {

	List<EmailLog> findByCategory(EmailLog.Category category);

	List<EmailLog> findByRecipientIgnoreCase(String recipient);

}
