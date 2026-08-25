package com.ahead.newrelictest.complex.config;

import com.ahead.newrelictest.complex.job.AbandonedCartJob;
import com.ahead.newrelictest.complex.job.InventoryReportJob;
import com.ahead.newrelictest.complex.job.ReportGenerationJob;
import com.ahead.newrelictest.complex.job.ShipmentTrackingJob;
import org.quartz.JobDetail;
import org.quartz.SimpleTrigger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.JobDetailFactoryBean;
import org.springframework.scheduling.quartz.SimpleTriggerFactoryBean;

@Configuration
public class QuartzConfig {

	@Bean
	public JobDetailFactoryBean inventoryReportJobDetail() {
		JobDetailFactoryBean factoryBean = new JobDetailFactoryBean();
		factoryBean.setJobClass(InventoryReportJob.class);
		factoryBean.setDurability(true);
		return factoryBean;
	}

	@Bean
	public SimpleTriggerFactoryBean inventoryReportTrigger(JobDetail inventoryReportJobDetail) {
		SimpleTriggerFactoryBean factoryBean = new SimpleTriggerFactoryBean();
		factoryBean.setJobDetail(inventoryReportJobDetail);
		factoryBean.setRepeatInterval(60000L);
		factoryBean.setRepeatCount(SimpleTrigger.REPEAT_INDEFINITELY);
		factoryBean.setStartDelay(10000L);
		return factoryBean;
	}

	@Bean
	public JobDetailFactoryBean abandonedCartJobDetail() {
		JobDetailFactoryBean factoryBean = new JobDetailFactoryBean();
		factoryBean.setJobClass(AbandonedCartJob.class);
		factoryBean.setDurability(true);
		return factoryBean;
	}

	@Bean
	public SimpleTriggerFactoryBean abandonedCartTrigger(JobDetail abandonedCartJobDetail) {
		SimpleTriggerFactoryBean factoryBean = new SimpleTriggerFactoryBean();
		factoryBean.setJobDetail(abandonedCartJobDetail);
		factoryBean.setRepeatInterval(300000L);
		factoryBean.setRepeatCount(SimpleTrigger.REPEAT_INDEFINITELY);
		factoryBean.setStartDelay(15000L);
		return factoryBean;
	}

	@Bean
	public JobDetailFactoryBean shipmentTrackingJobDetail() {
		JobDetailFactoryBean factoryBean = new JobDetailFactoryBean();
		factoryBean.setJobClass(ShipmentTrackingJob.class);
		factoryBean.setDurability(true);
		return factoryBean;
	}

	@Bean
	public SimpleTriggerFactoryBean shipmentTrackingTrigger(JobDetail shipmentTrackingJobDetail) {
		SimpleTriggerFactoryBean factoryBean = new SimpleTriggerFactoryBean();
		factoryBean.setJobDetail(shipmentTrackingJobDetail);
		factoryBean.setRepeatInterval(60000L);
		factoryBean.setRepeatCount(SimpleTrigger.REPEAT_INDEFINITELY);
		factoryBean.setStartDelay(20000L);
		return factoryBean;
	}

	@Bean
	public JobDetailFactoryBean reportGenerationJobDetail() {
		JobDetailFactoryBean factoryBean = new JobDetailFactoryBean();
		factoryBean.setJobClass(ReportGenerationJob.class);
		factoryBean.setDurability(true);
		return factoryBean;
	}

	@Bean
	public SimpleTriggerFactoryBean reportGenerationTrigger(JobDetail reportGenerationJobDetail) {
		SimpleTriggerFactoryBean factoryBean = new SimpleTriggerFactoryBean();
		factoryBean.setJobDetail(reportGenerationJobDetail);
		factoryBean.setRepeatInterval(86400000L);
		factoryBean.setRepeatCount(SimpleTrigger.REPEAT_INDEFINITELY);
		factoryBean.setStartDelay(30000L);
		return factoryBean;
	}

}
