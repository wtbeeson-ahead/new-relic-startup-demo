package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.TaxRate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaxRateRepository extends JpaRepository<TaxRate, Long> {

	Optional<TaxRate> findByCountryAndStateProvinceAndActiveTrue(String country, String stateProvince);

	Optional<TaxRate> findByCountryAndActiveTrue(String country);

	List<TaxRate> findByCountry(String country);

	List<TaxRate> findByActiveTrue();
}
