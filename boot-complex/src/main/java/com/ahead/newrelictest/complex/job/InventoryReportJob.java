package com.ahead.newrelictest.complex.job;

import com.ahead.newrelictest.complex.repository.ProductRepository;
import com.ahead.newrelictest.complex.service.InventoryAlertService;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

public class InventoryReportJob implements Job {

	private static final Logger log = LoggerFactory.getLogger(InventoryReportJob.class);

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private InventoryAlertService inventoryAlertService;

	@Override
	public void execute(JobExecutionContext context) {
		long productCount = productRepository.count();
		log.info("Inventory report: {} product(s) in catalog", productCount);
		inventoryAlertService.runFullSweep();
	}

}
