package com.ahead.newrelictest.complex.controller;

import com.ahead.newrelictest.complex.dto.BestsellerResponse;
import com.ahead.newrelictest.complex.dto.CustomerLifetimeValueResponse;
import com.ahead.newrelictest.complex.dto.CustomerSegmentResponse;
import com.ahead.newrelictest.complex.dto.InventoryTurnoverResponse;
import com.ahead.newrelictest.complex.dto.SalesReportResponse;
import com.ahead.newrelictest.complex.entity.SalesReportSnapshot;
import com.ahead.newrelictest.complex.repository.SalesReportSnapshotRepository;
import com.ahead.newrelictest.complex.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

	private final ReportService reportService;
	private final SalesReportSnapshotRepository salesReportSnapshotRepository;

	public ReportController(ReportService reportService, SalesReportSnapshotRepository salesReportSnapshotRepository) {
		this.reportService = reportService;
		this.salesReportSnapshotRepository = salesReportSnapshotRepository;
	}

	@GetMapping("/sales")
	public SalesReportResponse getSalesReport(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
		return reportService.generateSalesReport(start, end);
	}

	@GetMapping("/bestsellers")
	public List<BestsellerResponse> getBestsellers(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
			@RequestParam(defaultValue = "10") int limit) {
		return reportService.getBestsellers(start, end, limit);
	}

	@GetMapping("/customer-segments")
	public List<CustomerSegmentResponse> getCustomerSegments() {
		return reportService.getCustomerSegmentation();
	}

	@GetMapping("/customer-ltv")
	public List<CustomerLifetimeValueResponse> getCustomerLifetimeValue(@RequestParam(defaultValue = "10") int top) {
		return reportService.getCustomerLifetimeValue(top);
	}

	@GetMapping("/inventory-turnover")
	public List<InventoryTurnoverResponse> getInventoryTurnover(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
		return reportService.getInventoryTurnover(start, end);
	}

	@GetMapping("/sales/export/excel")
	public ResponseEntity<byte[]> exportSalesReportExcel(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
		byte[] excel = reportService.exportSalesReportToExcel(start, end);
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
				.header(HttpHeaders.CONTENT_DISPOSITION,
						ContentDisposition.attachment().filename("sales-report-" + start + "-to-" + end + ".xlsx").build().toString())
				.body(excel);
	}

	@GetMapping("/sales/export/pdf")
	public ResponseEntity<byte[]> exportSalesReportPdf(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
		byte[] pdf = reportService.exportSalesReportToPdf(start, end);
		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_PDF)
				.header(HttpHeaders.CONTENT_DISPOSITION,
						ContentDisposition.attachment().filename("sales-report-" + start + "-to-" + end + ".pdf").build().toString())
				.body(pdf);
	}

	@GetMapping("/history")
	public List<SalesReportSnapshot> getHistory() {
		return salesReportSnapshotRepository.findByPeriodTypeOrderByPeriodStartDesc(SalesReportSnapshot.PeriodType.DAILY);
	}

}
