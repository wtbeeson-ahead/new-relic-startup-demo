package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.PriceCalculationRequest;
import com.ahead.newrelictest.medium.dto.TaxRateRequest;
import com.ahead.newrelictest.medium.dto.TaxRateResponse;
import com.ahead.newrelictest.medium.service.TaxService;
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

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/tax-rates")
public class TaxRateController {

	private final TaxService taxService;

	public TaxRateController(TaxService taxService) {
		this.taxService = taxService;
	}

	@GetMapping
	public List<TaxRateResponse> findAll() {
		return taxService.findAll();
	}

	@GetMapping("/{id}")
	public TaxRateResponse findById(@PathVariable Long id) {
		return taxService.findById(id);
	}

	@GetMapping("/country/{country}")
	public List<TaxRateResponse> findByCountry(@PathVariable String country) {
		return taxService.findByCountry(country);
	}

	@GetMapping("/active")
	public List<TaxRateResponse> findActive() {
		return taxService.findActive();
	}

	@PostMapping("/calculate")
	public BigDecimal calculateTax(@RequestParam BigDecimal amount, @Valid @RequestBody PriceCalculationRequest request) {
		return taxService.calculateTax(amount, request.country(), request.state());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public TaxRateResponse create(@Valid @RequestBody TaxRateRequest request) {
		return taxService.create(request);
	}

	@PutMapping("/{id}")
	public TaxRateResponse update(@PathVariable Long id, @Valid @RequestBody TaxRateRequest request) {
		return taxService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		taxService.delete(id);
	}
}
