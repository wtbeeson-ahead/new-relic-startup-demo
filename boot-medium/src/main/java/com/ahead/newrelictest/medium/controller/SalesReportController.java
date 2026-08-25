package com.ahead.newrelictest.medium.controller;

import com.ahead.newrelictest.medium.dto.RevenueReportResponse;
import com.ahead.newrelictest.medium.dto.SalesTransactionResponse;
import com.ahead.newrelictest.medium.service.SalesTransactionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reports/sales")
public class SalesReportController {

	private final SalesTransactionService salesTransactionService;

	public SalesReportController(SalesTransactionService salesTransactionService) {
		this.salesTransactionService = salesTransactionService;
	}

	@GetMapping("/revenue")
	public RevenueReportResponse getRevenueReport(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
	) {
		return salesTransactionService.getRevenueReport(from, to);
	}

	@GetMapping("/transactions")
	public List<SalesTransactionResponse> getTransactions(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
			@RequestParam(required = false) Long bookId,
			@RequestParam(required = false) Long warehouseId
	) {
		if (from != null && to != null) {
			return salesTransactionService.findByDateRange(from, to);
		} else if (bookId != null) {
			return salesTransactionService.findByBookId(bookId);
		} else if (warehouseId != null) {
			return salesTransactionService.findByWarehouseId(warehouseId);
		} else {
			return salesTransactionService.findAll();
		}
	}

	@GetMapping("/bestsellers")
	public List<RevenueReportResponse.RevenueItem> getBestsellers(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
			@RequestParam(defaultValue = "10") int limit
	) {
		return salesTransactionService.getTopSellingBooks(from, to, limit);
	}

	@GetMapping("/by-warehouse")
	public List<RevenueReportResponse.RevenueItem> getRevenueByWarehouse(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
	) {
		return salesTransactionService.getRevenueByWarehouse(from, to);
	}
}
