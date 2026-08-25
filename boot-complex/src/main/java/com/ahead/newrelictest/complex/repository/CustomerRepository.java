package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

	List<Customer> findByMarketingEnabledTrue();

	List<Customer> findByMarketingEnabledTrueAndIdIn(List<Long> ids);

}
