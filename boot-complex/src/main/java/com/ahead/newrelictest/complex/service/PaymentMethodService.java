package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.dto.AddPaymentMethodRequest;
import com.ahead.newrelictest.complex.entity.Customer;
import com.ahead.newrelictest.complex.entity.PaymentMethod;
import com.ahead.newrelictest.complex.repository.CustomerRepository;
import com.ahead.newrelictest.complex.repository.PaymentMethodRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class PaymentMethodService {

	private final PaymentMethodRepository paymentMethodRepository;
	private final CustomerRepository customerRepository;

	public PaymentMethodService(PaymentMethodRepository paymentMethodRepository,
			CustomerRepository customerRepository) {
		this.paymentMethodRepository = paymentMethodRepository;
		this.customerRepository = customerRepository;
	}

	public List<PaymentMethod> list(Long customerId) {
		return paymentMethodRepository.findByCustomerId(customerId);
	}

	public PaymentMethod add(Long customerId, AddPaymentMethodRequest request) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new NoSuchElementException("Customer not found: " + customerId));

		if (request.makeDefault()) {
			clearExistingDefault(customerId);
		}

		PaymentMethod method = new PaymentMethod();
		method.setCustomer(customer);
		method.setType(request.type());
		method.setBrand(request.brand());
		method.setLast4(lastFourDigits(request.cardNumber()));
		method.setExpiryMonth(request.expiryMonth());
		method.setExpiryYear(request.expiryYear());
		method.setGatewayToken("tok_" + UUID.randomUUID());

		boolean hasNoExistingMethods = paymentMethodRepository.findByCustomerId(customerId).isEmpty();
		method.setDefault(request.makeDefault() || hasNoExistingMethods);

		return paymentMethodRepository.save(method);
	}

	public void remove(Long customerId, Long methodId) {
		PaymentMethod method = getForCustomer(customerId, methodId);
		paymentMethodRepository.delete(method);
	}

	public PaymentMethod setDefault(Long customerId, Long methodId) {
		clearExistingDefault(customerId);
		PaymentMethod method = getForCustomer(customerId, methodId);
		method.setDefault(true);
		return paymentMethodRepository.save(method);
	}

	private PaymentMethod getForCustomer(Long customerId, Long methodId) {
		PaymentMethod method = paymentMethodRepository.findById(methodId)
				.orElseThrow(() -> new NoSuchElementException("Payment method not found: " + methodId));
		if (!method.getCustomer().getId().equals(customerId)) {
			throw new NoSuchElementException("Payment method not found: " + methodId);
		}
		return method;
	}

	private void clearExistingDefault(Long customerId) {
		paymentMethodRepository.findByCustomerIdAndIsDefaultTrue(customerId).ifPresent(existing -> {
			existing.setDefault(false);
			paymentMethodRepository.save(existing);
		});
	}

	private String lastFourDigits(String cardNumber) {
		String digitsOnly = cardNumber.replaceAll("\\D", "");
		return digitsOnly.length() >= 4 ? digitsOnly.substring(digitsOnly.length() - 4) : digitsOnly;
	}

}
