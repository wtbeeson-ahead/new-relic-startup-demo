package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.dto.CustomerRequest;
import com.ahead.newrelictest.complex.dto.NotificationPreferenceRequest;
import com.ahead.newrelictest.complex.entity.Customer;
import com.ahead.newrelictest.complex.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CustomerService {

	private final CustomerRepository customerRepository;

	public CustomerService(CustomerRepository customerRepository) {
		this.customerRepository = customerRepository;
	}

	public List<Customer> findAll() {
		return customerRepository.findAll();
	}

	public Customer findById(Long id) {
		return customerRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Customer not found: " + id));
	}

	public Customer create(CustomerRequest request) {
		Customer customer = new Customer();
		customer.setName(request.name());
		customer.setEmail(request.email());
		return customerRepository.save(customer);
	}

	public Customer updateNotificationPreferences(Long id, NotificationPreferenceRequest request) {
		Customer customer = findById(id);
		customer.setOrderUpdatesEnabled(request.orderUpdatesEnabled());
		customer.setMarketingEnabled(request.marketingEnabled());
		return customerRepository.save(customer);
	}

}
