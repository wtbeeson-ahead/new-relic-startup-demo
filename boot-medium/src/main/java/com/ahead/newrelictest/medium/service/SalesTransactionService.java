package com.ahead.newrelictest.medium.service;

import com.ahead.newrelictest.medium.dto.RevenueReportResponse;
import com.ahead.newrelictest.medium.dto.SalesTransactionResponse;
import com.ahead.newrelictest.medium.entity.OrderItem;
import com.ahead.newrelictest.medium.entity.SalesOrder;
import com.ahead.newrelictest.medium.entity.SalesTransaction;
import com.ahead.newrelictest.medium.repository.SalesTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SalesTransactionService {

	private final SalesTransactionRepository salesTransactionRepository;

	public SalesTransactionService(SalesTransactionRepository salesTransactionRepository) {
		this.salesTransactionRepository = salesTransactionRepository;
	}

	public List<SalesTransactionResponse> findAll() {
		return salesTransactionRepository.findAll().stream()
				.map(SalesTransactionResponse::from)
				.collect(Collectors.toList());
	}

	public List<SalesTransactionResponse> findByDateRange(LocalDateTime start, LocalDateTime end) {
		return salesTransactionRepository.findByTransactionDateBetween(start, end).stream()
				.map(SalesTransactionResponse::from)
				.collect(Collectors.toList());
	}

	public List<SalesTransactionResponse> findByBookId(Long bookId) {
		return salesTransactionRepository.findByBookId(bookId).stream()
				.map(SalesTransactionResponse::from)
				.collect(Collectors.toList());
	}

	public List<SalesTransactionResponse> findByWarehouseId(Long warehouseId) {
		return salesTransactionRepository.findByWarehouseId(warehouseId).stream()
				.map(SalesTransactionResponse::from)
				.collect(Collectors.toList());
	}

	@Transactional
	public void recordTransactions(SalesOrder order) {
		for (OrderItem item : order.getItems()) {
			SalesTransaction transaction = new SalesTransaction();
			transaction.setTransactionDate(LocalDateTime.now());
			transaction.setOrder(order);
			transaction.setBook(item.getBook());
			transaction.setWarehouse(item.getWarehouse());
			transaction.setQuantity(item.getQuantity());
			transaction.setUnitPrice(item.getUnitPrice());
			transaction.setDiscountAmount(item.getDiscountAmount());
			transaction.setTaxAmount(item.getTaxAmount());
			transaction.setTotalAmount(item.getLineTotal());
			transaction.setCurrency(order.getCurrency());

			salesTransactionRepository.save(transaction);
		}
	}

	public RevenueReportResponse getRevenueReport(LocalDateTime start, LocalDateTime end) {
		List<SalesTransaction> transactions = salesTransactionRepository.findByTransactionDateBetween(start, end);

		BigDecimal totalRevenue = transactions.stream()
				.map(SalesTransaction::getTotalAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		List<RevenueReportResponse.RevenueItem> items = new ArrayList<>();

		return new RevenueReportResponse(start, end, totalRevenue, transactions.size(), items);
	}

	public List<RevenueReportResponse.RevenueItem> getTopSellingBooks(LocalDateTime start, LocalDateTime end, int limit) {
		List<Object[]> results = salesTransactionRepository.findTopSellingBooks(start, end);

		return results.stream()
				.limit(limit)
				.map(row -> new RevenueReportResponse.RevenueItem(
						(String) row[1],
						(BigDecimal) row[3],
						((Number) row[2]).intValue()
				))
				.collect(Collectors.toList());
	}

	public List<RevenueReportResponse.RevenueItem> getRevenueByWarehouse(LocalDateTime start, LocalDateTime end) {
		List<Object[]> results = salesTransactionRepository.findRevenueByWarehouse(start, end);

		return results.stream()
				.map(row -> new RevenueReportResponse.RevenueItem(
						(String) row[1],
						(BigDecimal) row[2],
						null
				))
				.collect(Collectors.toList());
	}
}
