package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.TaxRateRequest;
import com.ahead.newrelictest.medium.dto.TaxRateResponse;
import com.ahead.newrelictest.medium.entity.TaxRate;
import com.ahead.newrelictest.medium.repository.TaxRateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class TaxService {

	private final TaxRateRepository taxRateRepository;

	public TaxService(TaxRateRepository taxRateRepository) {
		this.taxRateRepository = taxRateRepository;
	}

	public List<TaxRateResponse> findAll() {
		return taxRateRepository.findAll().stream()
				.map(TaxRateResponse::from)
				.collect(Collectors.toList());
	}

	public TaxRateResponse findById(Long id) {
		TaxRate taxRate = taxRateRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Tax rate not found: " + id));
		return TaxRateResponse.from(taxRate);
	}

	public List<TaxRateResponse> findByCountry(String country) {
		return taxRateRepository.findByCountry(country).stream()
				.map(TaxRateResponse::from)
				.collect(Collectors.toList());
	}

	public List<TaxRateResponse> findActive() {
		return taxRateRepository.findByActiveTrue().stream()
				.map(TaxRateResponse::from)
				.collect(Collectors.toList());
	}

	@Transactional
	public TaxRateResponse create(TaxRateRequest request) {
		TaxRate taxRate = new TaxRate();
		taxRate.setCountry(request.country());
		taxRate.setStateProvince(request.stateProvince());
		taxRate.setCity(request.city());
		taxRate.setTaxType(request.taxType());
		taxRate.setRate(request.rate());
		taxRate.setActive(request.active() != null ? request.active() : true);

		taxRate = taxRateRepository.save(taxRate);
		return TaxRateResponse.from(taxRate);
	}

	@Transactional
	public TaxRateResponse update(Long id, TaxRateRequest request) {
		TaxRate taxRate = taxRateRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Tax rate not found: " + id));

		taxRate.setCountry(request.country());
		taxRate.setStateProvince(request.stateProvince());
		taxRate.setCity(request.city());
		taxRate.setTaxType(request.taxType());
		taxRate.setRate(request.rate());
		if (request.active() != null) {
			taxRate.setActive(request.active());
		}

		taxRate = taxRateRepository.save(taxRate);
		return TaxRateResponse.from(taxRate);
	}

	@Transactional
	public void delete(Long id) {
		if (!taxRateRepository.existsById(id)) {
			throw new NoSuchElementException("Tax rate not found: " + id);
		}
		taxRateRepository.deleteById(id);
	}

	public BigDecimal calculateTax(BigDecimal amount, String country, String state) {
		TaxRate taxRate = null;

		if (state != null && !state.isEmpty()) {
			taxRate = taxRateRepository.findByCountryAndStateProvinceAndActiveTrue(country, state)
					.orElse(null);
		}

		if (taxRate == null) {
			taxRate = taxRateRepository.findByCountryAndActiveTrue(country)
					.orElse(null);
		}

		if (taxRate == null) {
			return BigDecimal.ZERO;
		}

		return amount.multiply(taxRate.getRate()).setScale(2, RoundingMode.HALF_UP);
	}
}
