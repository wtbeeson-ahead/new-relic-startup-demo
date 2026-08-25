package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.CustomerAddressRequest;
import com.ahead.newrelictest.medium.dto.CustomerAddressResponse;
import com.ahead.newrelictest.medium.dto.CustomerRequest;
import com.ahead.newrelictest.medium.dto.CustomerResponse;
import com.ahead.newrelictest.medium.dto.CustomerSearchRequest;
import com.ahead.newrelictest.medium.dto.UpdateCustomerRequest;
import com.ahead.newrelictest.medium.entity.CustomerStatus;
import com.ahead.newrelictest.medium.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

	private final CustomerService customerService;

	public CustomerController(CustomerService customerService) {
		this.customerService = customerService;
	}

	@GetMapping
	public List<CustomerResponse> findAll(
			@RequestParam(required = false) String email,
			@RequestParam(required = false) String lastName,
			@RequestParam(required = false) CustomerStatus status,
			@RequestParam(required = false) String loyaltyTier
	) {
		if (email != null || lastName != null || status != null || loyaltyTier != null) {
			CustomerSearchRequest searchRequest = new CustomerSearchRequest(
					email,
					lastName,
					status,
					loyaltyTier != null ? com.ahead.newrelictest.medium.entity.LoyaltyTier.valueOf(loyaltyTier) : null
			);
			return customerService.search(searchRequest);
		}
		return customerService.findAll();
	}

	@GetMapping("/{id}")
	public CustomerResponse findById(@PathVariable Long id) {
		return customerService.findById(id);
	}

	@GetMapping("/email/{email}")
	public CustomerResponse findByEmail(@PathVariable String email) {
		return customerService.findByEmail(email);
	}

	@GetMapping("/customer-id/{customerId}")
	public CustomerResponse findByCustomerId(@PathVariable String customerId) {
		return customerService.findByCustomerId(customerId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CustomerResponse create(@Valid @RequestBody CustomerRequest request) {
		return customerService.create(request);
	}

	@PutMapping("/{id}")
	public CustomerResponse update(@PathVariable Long id, @Valid @RequestBody UpdateCustomerRequest request) {
		return customerService.update(id, request);
	}

	@PutMapping("/{id}/status")
	public CustomerResponse updateStatus(@PathVariable Long id, @RequestParam CustomerStatus status) {
		return customerService.updateStatus(id, status);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		customerService.delete(id);
	}

	@PostMapping("/{id}/addresses")
	@ResponseStatus(HttpStatus.CREATED)
	public CustomerAddressResponse addAddress(@PathVariable Long id, @Valid @RequestBody CustomerAddressRequest request) {
		return customerService.addAddress(id, request);
	}

	@PutMapping("/{id}/addresses/{addressId}")
	public CustomerAddressResponse updateAddress(
			@PathVariable Long id,
			@PathVariable Long addressId,
			@Valid @RequestBody CustomerAddressRequest request
	) {
		return customerService.updateAddress(id, addressId, request);
	}

	@DeleteMapping("/{id}/addresses/{addressId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteAddress(@PathVariable Long id, @PathVariable Long addressId) {
		customerService.deleteAddress(id, addressId);
	}

	@GetMapping("/{id}/addresses")
	public List<CustomerAddressResponse> getAddresses(@PathVariable Long id) {
		return customerService.findById(id).addresses();
	}

	@GetMapping("/{id}/addresses/default")
	public CustomerAddressResponse getDefaultAddress(@PathVariable Long id) {
		return customerService.getDefaultAddress(id);
	}
}
