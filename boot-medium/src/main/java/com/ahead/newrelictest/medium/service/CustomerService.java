package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.CustomerAddressRequest;
import com.ahead.newrelictest.medium.dto.CustomerAddressResponse;
import com.ahead.newrelictest.medium.dto.CustomerRequest;
import com.ahead.newrelictest.medium.dto.CustomerResponse;
import com.ahead.newrelictest.medium.dto.CustomerSearchRequest;
import com.ahead.newrelictest.medium.dto.UpdateCustomerRequest;
import com.ahead.newrelictest.medium.entity.Customer;
import com.ahead.newrelictest.medium.entity.CustomerAddress;
import com.ahead.newrelictest.medium.entity.CustomerStatus;
import com.ahead.newrelictest.medium.entity.LoyaltyTier;
import com.ahead.newrelictest.medium.exception.CustomerNotFoundException;
import com.ahead.newrelictest.medium.exception.DuplicateCustomerException;
import com.ahead.newrelictest.medium.repository.CustomerAddressRepository;
import com.ahead.newrelictest.medium.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class CustomerService {

	private final CustomerRepository customerRepository;
	private final CustomerAddressRepository customerAddressRepository;

	public CustomerService(CustomerRepository customerRepository,
						   CustomerAddressRepository customerAddressRepository) {
		this.customerRepository = customerRepository;
		this.customerAddressRepository = customerAddressRepository;
	}

	public List<CustomerResponse> findAll() {
		return customerRepository.findAll().stream()
				.map(customer -> {
					List<CustomerAddressResponse> addresses = getCustomerAddresses(customer.getId());
					return CustomerResponse.from(customer, addresses);
				})
				.collect(Collectors.toList());
	}

	public CustomerResponse findById(Long id) {
		Customer customer = customerRepository.findById(id)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + id));
		List<CustomerAddressResponse> addresses = getCustomerAddresses(id);
		return CustomerResponse.from(customer, addresses);
	}

	public CustomerResponse findByCustomerId(String customerId) {
		Customer customer = customerRepository.findByCustomerId(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));
		List<CustomerAddressResponse> addresses = getCustomerAddresses(customer.getId());
		return CustomerResponse.from(customer, addresses);
	}

	public CustomerResponse findByEmail(String email) {
		Customer customer = customerRepository.findByEmail(email)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found with email: " + email));
		List<CustomerAddressResponse> addresses = getCustomerAddresses(customer.getId());
		return CustomerResponse.from(customer, addresses);
	}

	public List<CustomerResponse> search(CustomerSearchRequest request) {
		List<Customer> customers = new ArrayList<>();

		if (request.email() != null && !request.email().isEmpty()) {
			customers = customerRepository.findByEmailContainingIgnoreCase(request.email());
		} else if (request.lastName() != null && !request.lastName().isEmpty()) {
			customers = customerRepository.findByLastNameContainingIgnoreCase(request.lastName());
		} else if (request.status() != null) {
			customers = customerRepository.findByStatus(request.status());
		} else if (request.loyaltyTier() != null) {
			customers = customerRepository.findByLoyaltyTier(request.loyaltyTier());
		} else {
			customers = customerRepository.findAll();
		}

		return customers.stream()
				.map(customer -> {
					List<CustomerAddressResponse> addresses = getCustomerAddresses(customer.getId());
					return CustomerResponse.from(customer, addresses);
				})
				.collect(Collectors.toList());
	}

	@Transactional
	public CustomerResponse create(CustomerRequest request) {
		if (customerRepository.findByEmail(request.email()).isPresent()) {
			throw new DuplicateCustomerException("Customer with email " + request.email() + " already exists");
		}

		Customer customer = new Customer();
		customer.setFirstName(request.firstName());
		customer.setLastName(request.lastName());
		customer.setEmail(request.email());
		customer.setPhone(request.phone());
		customer.setDateOfBirth(request.dateOfBirth());
		customer.setPreferredCurrency(request.preferredCurrency());

		customer = customerRepository.save(customer);
		return CustomerResponse.from(customer, new ArrayList<>());
	}

	@Transactional
	public CustomerResponse update(Long id, UpdateCustomerRequest request) {
		Customer customer = customerRepository.findById(id)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + id));

		if (request.firstName() != null) {
			customer.setFirstName(request.firstName());
		}
		if (request.lastName() != null) {
			customer.setLastName(request.lastName());
		}
		if (request.phone() != null) {
			customer.setPhone(request.phone());
		}
		if (request.dateOfBirth() != null) {
			customer.setDateOfBirth(request.dateOfBirth());
		}
		if (request.preferredCurrency() != null) {
			customer.setPreferredCurrency(request.preferredCurrency());
		}
		if (request.notes() != null) {
			customer.setNotes(request.notes());
		}

		customer = customerRepository.save(customer);
		List<CustomerAddressResponse> addresses = getCustomerAddresses(id);
		return CustomerResponse.from(customer, addresses);
	}

	@Transactional
	public CustomerResponse updateStatus(Long id, CustomerStatus status) {
		Customer customer = customerRepository.findById(id)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + id));

		customer.setStatus(status);
		customer = customerRepository.save(customer);
		List<CustomerAddressResponse> addresses = getCustomerAddresses(id);
		return CustomerResponse.from(customer, addresses);
	}

	@Transactional
	public void delete(Long id) {
		Customer customer = customerRepository.findById(id)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + id));

		customer.setStatus(CustomerStatus.DELETED);
		customerRepository.save(customer);
	}

	@Transactional
	public CustomerAddressResponse addAddress(Long customerId, CustomerAddressRequest request) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		if (Boolean.TRUE.equals(request.isDefault())) {
			customerAddressRepository.findByCustomerIdAndIsDefaultTrue(customerId)
					.ifPresent(existingDefault -> {
						existingDefault.setIsDefault(false);
						customerAddressRepository.save(existingDefault);
					});
		}

		CustomerAddress address = new CustomerAddress();
		address.setCustomer(customer);
		address.setAddressType(request.addressType());
		address.setStreet1(request.street1());
		address.setStreet2(request.street2());
		address.setCity(request.city());
		address.setState(request.state());
		address.setPostalCode(request.postalCode());
		address.setCountry(request.country());
		address.setIsDefault(request.isDefault() != null ? request.isDefault() : false);

		address = customerAddressRepository.save(address);
		return CustomerAddressResponse.from(address);
	}

	@Transactional
	public CustomerAddressResponse updateAddress(Long customerId, Long addressId, CustomerAddressRequest request) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		CustomerAddress address = customerAddressRepository.findById(addressId)
				.orElseThrow(() -> new NoSuchElementException("Address not found: " + addressId));

		if (!address.getCustomer().getId().equals(customerId)) {
			throw new IllegalArgumentException("Address does not belong to this customer");
		}

		if (Boolean.TRUE.equals(request.isDefault()) && !address.getIsDefault()) {
			customerAddressRepository.findByCustomerIdAndIsDefaultTrue(customerId)
					.ifPresent(existingDefault -> {
						existingDefault.setIsDefault(false);
						customerAddressRepository.save(existingDefault);
					});
		}

		address.setAddressType(request.addressType());
		address.setStreet1(request.street1());
		address.setStreet2(request.street2());
		address.setCity(request.city());
		address.setState(request.state());
		address.setPostalCode(request.postalCode());
		address.setCountry(request.country());
		if (request.isDefault() != null) {
			address.setIsDefault(request.isDefault());
		}

		address = customerAddressRepository.save(address);
		return CustomerAddressResponse.from(address);
	}

	@Transactional
	public void deleteAddress(Long customerId, Long addressId) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		CustomerAddress address = customerAddressRepository.findById(addressId)
				.orElseThrow(() -> new NoSuchElementException("Address not found: " + addressId));

		if (!address.getCustomer().getId().equals(customerId)) {
			throw new IllegalArgumentException("Address does not belong to this customer");
		}

		customerAddressRepository.delete(address);
	}

	public CustomerAddressResponse getDefaultAddress(Long customerId) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		return customerAddressRepository.findByCustomerIdAndIsDefaultTrue(customerId)
				.map(CustomerAddressResponse::from)
				.orElseThrow(() -> new NoSuchElementException("No default address found for customer: " + customerId));
	}

	private List<CustomerAddressResponse> getCustomerAddresses(Long customerId) {
		return customerAddressRepository.findByCustomerId(customerId).stream()
				.map(CustomerAddressResponse::from)
				.collect(Collectors.toList());
	}

	@Transactional
	public void updateLoyaltyPoints(Long customerId, Integer points) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		customer.setLoyaltyPoints(customer.getLoyaltyPoints() + points);
		customer.setLoyaltyTier(calculateLoyaltyTier(customer.getLoyaltyPoints()));
		customerRepository.save(customer);
	}

	@Transactional
	public void updateTotalSpent(Long customerId, BigDecimal amount) {
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));

		customer.setTotalSpent(customer.getTotalSpent().add(amount));
		customerRepository.save(customer);
	}

	public LoyaltyTier calculateLoyaltyTier(Integer points) {
		if (points >= 5000) {
			return LoyaltyTier.PLATINUM;
		} else if (points >= 2500) {
			return LoyaltyTier.GOLD;
		} else if (points >= 1000) {
			return LoyaltyTier.SILVER;
		} else {
			return LoyaltyTier.BRONZE;
		}
	}
}
