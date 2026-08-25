package com.ahead.newrelictest.medium.scheduler;

import com.ahead.newrelictest.medium.dto.LowStockAlert;
import com.ahead.newrelictest.medium.service.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LowStockAlertScheduler {

	private static final Logger logger = LoggerFactory.getLogger(LowStockAlertScheduler.class);

	private final InventoryService inventoryService;

	public LowStockAlertScheduler(InventoryService inventoryService) {
		this.inventoryService = inventoryService;
	}

	@Scheduled(cron = "0 0 9 * * *")
	public void checkLowStock() {
		List<LowStockAlert> alerts = inventoryService.getLowStockAlerts();
		if (!alerts.isEmpty()) {
			logger.warn("Low stock alert: {} items need restocking", alerts.size());
			alerts.forEach(alert ->
					logger.warn("Low stock: {} at {} - Current: {}, Reorder Point: {}, Suggested Reorder: {}",
							alert.bookTitle(), alert.warehouseName(), alert.currentStock(),
							alert.reorderPoint(), alert.reorderQuantity())
			);
		} else {
			logger.info("Low stock check completed - all inventory levels are adequate");
		}
	}
}
