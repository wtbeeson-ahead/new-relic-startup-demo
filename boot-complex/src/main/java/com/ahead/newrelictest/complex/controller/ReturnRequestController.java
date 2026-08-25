package com.ahead.newrelictest.complex.controller;

import com.ahead.newrelictest.complex.dto.ReturnRequestDto;
import com.ahead.newrelictest.complex.entity.ReturnRequest;
import com.ahead.newrelictest.complex.service.ReturnService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
public class ReturnRequestController {

	private final ReturnService returnService;

	public ReturnRequestController(ReturnService returnService) {
		this.returnService = returnService;
	}

	@PostMapping("/api/orders/{orderId}/returns")
	@ResponseStatus(HttpStatus.CREATED)
	public ReturnRequest create(@PathVariable Long orderId, @Valid @RequestBody ReturnRequestDto request) {
		return returnService.createReturnRequest(orderId, request);
	}

	@GetMapping("/api/orders/{orderId}/returns")
	public List<ReturnRequest> findByOrder(@PathVariable Long orderId) {
		return returnService.findByOrder(orderId);
	}

	@GetMapping("/api/returns")
	public List<ReturnRequest> findAll(@RequestParam(required = false) ReturnRequest.Status status) {
		return returnService.findAll(status);
	}

	@GetMapping("/api/returns/{id}")
	public ReturnRequest findById(@PathVariable Long id) {
		return returnService.findById(id);
	}

	@PutMapping("/api/returns/{id}/approve")
	public ReturnRequest approve(@PathVariable Long id) {
		return returnService.approve(id);
	}

	@PutMapping("/api/returns/{id}/reject")
	public ReturnRequest reject(@PathVariable Long id, @RequestParam(required = false) String note) {
		return returnService.reject(id, note);
	}

	@PutMapping("/api/returns/{id}/receive")
	public ReturnRequest receive(@PathVariable Long id) {
		return returnService.markReceived(id);
	}

	@PutMapping("/api/returns/{id}/refund")
	public ReturnRequest refund(@PathVariable Long id) {
		return returnService.refund(id);
	}

}
