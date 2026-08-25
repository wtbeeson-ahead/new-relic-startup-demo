package com.ahead.newrelictest.complex.controller;

import com.ahead.newrelictest.complex.entity.EmailLog;
import com.ahead.newrelictest.complex.repository.EmailLogRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/email-logs")
public class EmailLogController {

	private final EmailLogRepository emailLogRepository;

	public EmailLogController(EmailLogRepository emailLogRepository) {
		this.emailLogRepository = emailLogRepository;
	}

	@GetMapping
	public List<EmailLog> findAll(@RequestParam(required = false) EmailLog.Category category) {
		return category != null ? emailLogRepository.findByCategory(category) : emailLogRepository.findAll();
	}

}
