package com.ahead.newrelictest.complex.controller;

import com.ahead.newrelictest.complex.service.CategoryService;
import com.ahead.newrelictest.complex.service.OrderService;
import com.ahead.newrelictest.complex.service.ProductService;
import com.ahead.newrelictest.complex.service.ReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
public class DashboardController {

	private final ProductService productService;
	private final CategoryService categoryService;
	private final OrderService orderService;
	private final ReportService reportService;

	public DashboardController(ProductService productService, CategoryService categoryService,
			OrderService orderService, ReportService reportService) {
		this.productService = productService;
		this.categoryService = categoryService;
		this.orderService = orderService;
		this.reportService = reportService;
	}

	@GetMapping("/dashboard")
	public String dashboard(Model model) {
		model.addAttribute("products", productService.findAll());
		model.addAttribute("categories", categoryService.findAll());
		model.addAttribute("orders", orderService.findAll());

		LocalDate end = LocalDate.now();
		LocalDate start = end.minusDays(29);
		model.addAttribute("salesReport", reportService.generateSalesReport(start, end));
		model.addAttribute("bestsellers", reportService.getBestsellers(start, end, 5));
		model.addAttribute("customerSegments", reportService.getCustomerSegmentation());
		return "dashboard";
	}

}
