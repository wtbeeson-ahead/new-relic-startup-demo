package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.CustomerAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerAddressRepository extends JpaRepository<CustomerAddress, Long> {

	List<CustomerAddress> findByCustomerId(Long customerId);

	Optional<CustomerAddress> findByCustomerIdAndIsDefaultTrue(Long customerId);
}
