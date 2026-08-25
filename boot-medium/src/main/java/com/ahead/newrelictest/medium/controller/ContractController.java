package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.ContractRequest;
import com.ahead.newrelictest.medium.dto.ContractResponse;
import com.ahead.newrelictest.medium.dto.ContractRightsRequest;
import com.ahead.newrelictest.medium.dto.ContractRightsResponse;
import com.ahead.newrelictest.medium.dto.UpdateContractRequest;
import com.ahead.newrelictest.medium.entity.ContractStatus;
import com.ahead.newrelictest.medium.service.ContractService;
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
@RequestMapping("/api/contracts")
public class ContractController {

	private final ContractService contractService;

	public ContractController(ContractService contractService) {
		this.contractService = contractService;
	}

	@GetMapping
	public List<ContractResponse> findAll() {
		return contractService.findAll();
	}

	@GetMapping("/{id}")
	public ContractResponse findById(@PathVariable Long id) {
		return contractService.findById(id);
	}

	@GetMapping("/uuid/{contractId}")
	public ContractResponse findByContractId(@PathVariable String contractId) {
		return contractService.findByContractId(contractId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ContractResponse create(@Valid @RequestBody ContractRequest request) {
		return contractService.create(request);
	}

	@PutMapping("/{id}")
	public ContractResponse update(@PathVariable Long id, @RequestBody UpdateContractRequest request) {
		return contractService.update(id, request);
	}

	@PutMapping("/{id}/status")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void updateStatus(@PathVariable Long id, @RequestParam ContractStatus status) {
		contractService.updateStatus(id, status);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		contractService.updateStatus(id, ContractStatus.TERMINATED);
	}

	@PostMapping("/{id}/rights")
	@ResponseStatus(HttpStatus.CREATED)
	public ContractRightsResponse addRights(@PathVariable Long id, @Valid @RequestBody ContractRightsRequest request) {
		return contractService.addRights(id, request);
	}

	@DeleteMapping("/{id}/rights/{rightsId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void removeRights(@PathVariable Long id, @PathVariable Long rightsId) {
		contractService.removeRights(id, rightsId);
	}

	@GetMapping("/expiring")
	public List<?> getExpiringContracts(@RequestParam(defaultValue = "30") int days) {
		return contractService.checkExpiring(days);
	}
}
