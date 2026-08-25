package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.dto.MarketingCampaignRequest;
import com.ahead.newrelictest.complex.entity.Customer;
import com.ahead.newrelictest.complex.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CampaignService {

	private final CustomerRepository customerRepository;
	private final EmailNotificationService emailNotificationService;

	public CampaignService(CustomerRepository customerRepository, EmailNotificationService emailNotificationService) {
		this.customerRepository = customerRepository;
		this.emailNotificationService = emailNotificationService;
	}

	public int sendCampaign(MarketingCampaignRequest request) {
		List<Customer> targets = (request.customerIds() == null || request.customerIds().isEmpty())
				? customerRepository.findByMarketingEnabledTrue()
				: customerRepository.findByMarketingEnabledTrueAndIdIn(request.customerIds());

		for (Customer customer : targets) {
			emailNotificationService.sendMarketingEmail(customer, request.subject(), request.message());
		}

		return targets.size();
	}

}
