package com.ahead.newrelictest.complex.service;

import com.ahead.newrelictest.complex.dto.BestsellerResponse;
import com.ahead.newrelictest.complex.dto.CustomerLifetimeValueResponse;
import com.ahead.newrelictest.complex.dto.CustomerSegmentResponse;
import com.ahead.newrelictest.complex.dto.DailyRevenuePoint;
import com.ahead.newrelictest.complex.dto.InventoryTurnoverResponse;
import com.ahead.newrelictest.complex.dto.SalesReportResponse;
import com.ahead.newrelictest.complex.entity.Customer;
import com.ahead.newrelictest.complex.entity.Order;
import com.ahead.newrelictest.complex.entity.Product;
import com.ahead.newrelictest.complex.repository.CustomerRepository;
import com.ahead.newrelictest.complex.repository.OrderItemRepository;
import com.ahead.newrelictest.complex.repository.OrderRepository;
import com.ahead.newrelictest.complex.repository.ProductRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

	private final OrderRepository orderRepository;
	private final OrderItemRepository orderItemRepository;
	private final CustomerRepository customerRepository;
	private final ProductRepository productRepository;

	public ReportService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
			CustomerRepository customerRepository, ProductRepository productRepository) {
		this.orderRepository = orderRepository;
		this.orderItemRepository = orderItemRepository;
		this.customerRepository = customerRepository;
		this.productRepository = productRepository;
	}

	public SalesReportResponse generateSalesReport(LocalDate start, LocalDate end) {
		Instant startInstant = start.atStartOfDay(ZoneOffset.UTC).toInstant();
		Instant endInstant = end.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

		List<Order> orders = orderRepository.findNonCancelledBetween(startInstant, endInstant, Order.Status.CANCELLED);

		Map<LocalDate, List<Order>> byDay = new java.util.TreeMap<>();
		for (Order order : orders) {
			LocalDate day = order.getPlacedAt().atZone(ZoneOffset.UTC).toLocalDate();
			byDay.computeIfAbsent(day, d -> new ArrayList<>()).add(order);
		}

		List<DailyRevenuePoint> revenueByDay = new ArrayList<>();
		for (LocalDate day = start; !day.isAfter(end); day = day.plusDays(1)) {
			List<Order> dayOrders = byDay.getOrDefault(day, List.of());
			BigDecimal dayRevenue = dayOrders.stream().map(Order::getTotal).filter(java.util.Objects::nonNull)
					.reduce(BigDecimal.ZERO, BigDecimal::add);
			revenueByDay.add(new DailyRevenuePoint(day, dayRevenue, dayOrders.size()));
		}

		BigDecimal totalRevenue = orders.stream().map(Order::getTotal).filter(java.util.Objects::nonNull)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		long totalOrders = orders.size();
		BigDecimal averageOrderValue = totalOrders == 0
				? BigDecimal.ZERO
				: totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP);

		return new SalesReportResponse(start, end, totalRevenue, totalOrders, averageOrderValue, revenueByDay);
	}

	public List<BestsellerResponse> getBestsellers(LocalDate start, LocalDate end, int limit) {
		Instant startInstant = start.atStartOfDay(ZoneOffset.UTC).toInstant();
		Instant endInstant = end.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

		List<Object[]> rows = orderItemRepository.findTopSellingProducts(startInstant, endInstant,
				Order.Status.CANCELLED, Pageable.ofSize(limit));

		List<BestsellerResponse> results = new ArrayList<>();
		for (Object[] row : rows) {
			Long productId = (Long) row[0];
			String productName = (String) row[1];
			long unitsSold = ((Number) row[2]).longValue();
			BigDecimal revenue = row[3] instanceof BigDecimal bd ? bd : BigDecimal.valueOf(((Number) row[3]).doubleValue());
			results.add(new BestsellerResponse(productId, productName, unitsSold, revenue));
		}
		return results;
	}

	public List<CustomerSegmentResponse> getCustomerSegmentation() {
		List<Object[]> rows = orderRepository.aggregateLifetimeValueByCustomer(Order.Status.CANCELLED);
		Map<Long, BigDecimal> ltvByCustomer = new java.util.HashMap<>();
		for (Object[] row : rows) {
			Long customerId = (Long) row[0];
			BigDecimal ltv = row[1] instanceof BigDecimal bd ? bd : BigDecimal.valueOf(((Number) row[1]).doubleValue());
			ltvByCustomer.put(customerId, ltv);
		}

		Map<Customer.Tier, List<BigDecimal>> valuesByTier = new EnumMap<>(Customer.Tier.class);
		for (Customer customer : customerRepository.findAll()) {
			BigDecimal ltv = ltvByCustomer.getOrDefault(customer.getId(), BigDecimal.ZERO);
			valuesByTier.computeIfAbsent(customer.getTier(), t -> new ArrayList<>()).add(ltv);
		}

		List<CustomerSegmentResponse> results = new ArrayList<>();
		for (Customer.Tier tier : Customer.Tier.values()) {
			List<BigDecimal> values = valuesByTier.getOrDefault(tier, List.of());
			long count = values.size();
			BigDecimal total = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
			BigDecimal average = count == 0 ? BigDecimal.ZERO : total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
			results.add(new CustomerSegmentResponse(tier, count, total, average));
		}
		return results;
	}

	public List<CustomerLifetimeValueResponse> getCustomerLifetimeValue(int topN) {
		List<Object[]> rows = orderRepository.aggregateLifetimeValueByCustomer(Order.Status.CANCELLED);
		Map<Long, Customer> customersById = new java.util.HashMap<>();
		for (Customer customer : customerRepository.findAll()) {
			customersById.put(customer.getId(), customer);
		}

		List<CustomerLifetimeValueResponse> results = new ArrayList<>();
		for (Object[] row : rows) {
			Long customerId = (Long) row[0];
			BigDecimal ltv = row[1] instanceof BigDecimal bd ? bd : BigDecimal.valueOf(((Number) row[1]).doubleValue());
			long orderCount = ((Number) row[2]).longValue();
			Customer customer = customersById.get(customerId);
			if (customer == null) {
				continue;
			}
			results.add(new CustomerLifetimeValueResponse(customerId, customer.getName(), customer.getEmail(),
					customer.getTier(), orderCount, ltv));
		}
		return results.stream()
				.sorted(Comparator.comparing(CustomerLifetimeValueResponse::lifetimeValue).reversed())
				.limit(topN)
				.toList();
	}

	public List<InventoryTurnoverResponse> getInventoryTurnover(LocalDate start, LocalDate end) {
		Instant startInstant = start.atStartOfDay(ZoneOffset.UTC).toInstant();
		Instant endInstant = end.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

		List<Object[]> rows = orderItemRepository.sumQuantitySoldByProduct(startInstant, endInstant, Order.Status.CANCELLED);
		Map<Long, Long> unitsSoldByProduct = new java.util.HashMap<>();
		for (Object[] row : rows) {
			Long productId = (Long) row[0];
			long unitsSold = ((Number) row[2]).longValue();
			unitsSoldByProduct.put(productId, unitsSold);
		}

		List<InventoryTurnoverResponse> results = new ArrayList<>();
		for (Product product : productRepository.findAll()) {
			long unitsSold = unitsSoldByProduct.getOrDefault(product.getId(), 0L);
			int currentStock = product.getStockQuantity();
			double turnoverRatio = currentStock == 0 ? 0.0 : (double) unitsSold / currentStock;
			results.add(new InventoryTurnoverResponse(product.getId(), product.getName(), unitsSold, currentStock, turnoverRatio));
		}
		return results;
	}

	public byte[] exportSalesReportToExcel(LocalDate start, LocalDate end) {
		SalesReportResponse report = generateSalesReport(start, end);
		try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
			Sheet sheet = workbook.createSheet("Sales Report");

			Row header = sheet.createRow(0);
			header.createCell(0).setCellValue("Date");
			header.createCell(1).setCellValue("Revenue");
			header.createCell(2).setCellValue("Order Count");

			int rowIndex = 1;
			for (DailyRevenuePoint point : report.revenueByDay()) {
				Row row = sheet.createRow(rowIndex++);
				row.createCell(0).setCellValue(point.date().toString());
				row.createCell(1).setCellValue(point.revenue().doubleValue());
				row.createCell(2).setCellValue(point.orderCount());
			}

			Row summaryRow = sheet.createRow(rowIndex + 1);
			Cell summaryLabel = summaryRow.createCell(0);
			summaryLabel.setCellValue("Total");
			summaryRow.createCell(1).setCellValue(report.totalRevenue().doubleValue());
			summaryRow.createCell(2).setCellValue(report.totalOrders());

			for (int i = 0; i < 3; i++) {
				sheet.autoSizeColumn(i);
			}

			workbook.write(out);
			return out.toByteArray();
		} catch (IOException e) {
			throw new UncheckedIOException("Failed to generate Excel sales report", e);
		}
	}

	public byte[] exportSalesReportToPdf(LocalDate start, LocalDate end) {
		SalesReportResponse report = generateSalesReport(start, end);
		try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
			Document document = new Document(PageSize.A4);
			PdfWriter.getInstance(document, out);
			document.open();

			Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
			document.add(new Paragraph("Sales Report: " + start + " to " + end, titleFont));
			document.add(new Paragraph(" "));
			document.add(new Paragraph("Total Revenue: " + report.totalRevenue()));
			document.add(new Paragraph("Total Orders: " + report.totalOrders()));
			document.add(new Paragraph("Average Order Value: " + report.averageOrderValue()));
			document.add(new Paragraph(" "));

			PdfPTable table = new PdfPTable(3);
			table.addCell(headerCell("Date"));
			table.addCell(headerCell("Revenue"));
			table.addCell(headerCell("Order Count"));
			for (DailyRevenuePoint point : report.revenueByDay()) {
				table.addCell(point.date().toString());
				table.addCell(point.revenue().toString());
				table.addCell(String.valueOf(point.orderCount()));
			}
			document.add(table);

			document.close();
			return out.toByteArray();
		} catch (IOException e) {
			throw new UncheckedIOException("Failed to generate PDF sales report", e);
		} catch (com.lowagie.text.DocumentException e) {
			throw new IllegalStateException("Failed to generate PDF sales report", e);
		}
	}

	private PdfPCell headerCell(String text) {
		PdfPCell cell = new PdfPCell(new Paragraph(text, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11)));
		cell.setHorizontalAlignment(Element.ALIGN_CENTER);
		return cell;
	}

}
