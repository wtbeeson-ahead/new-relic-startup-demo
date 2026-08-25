package com.ahead.newrelictest.complex.job;

import com.ahead.newrelictest.complex.dto.SalesReportResponse;
import com.ahead.newrelictest.complex.entity.SalesReportSnapshot;
import com.ahead.newrelictest.complex.repository.SalesReportSnapshotRepository;
import com.ahead.newrelictest.complex.service.ReportService;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.ZoneOffset;

public class ReportGenerationJob implements Job {

	private static final Logger log = LoggerFactory.getLogger(ReportGenerationJob.class);

	@Autowired
	private ReportService reportService;

	@Autowired
	private SalesReportSnapshotRepository salesReportSnapshotRepository;

	@Override
	public void execute(JobExecutionContext context) {
		LocalDate yesterday = LocalDate.now(ZoneOffset.UTC).minusDays(1);
		SalesReportResponse report = reportService.generateSalesReport(yesterday, yesterday);

		SalesReportSnapshot snapshot = new SalesReportSnapshot();
		snapshot.setPeriodType(SalesReportSnapshot.PeriodType.DAILY);
		snapshot.setPeriodStart(yesterday.atStartOfDay(ZoneOffset.UTC).toInstant());
		snapshot.setPeriodEnd(yesterday.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant());
		snapshot.setTotalRevenue(report.totalRevenue());
		snapshot.setTotalOrders(report.totalOrders());
		salesReportSnapshotRepository.save(snapshot);

		log.info("Daily sales report generated for {}: revenue={}, orders={}", yesterday,
				report.totalRevenue(), report.totalOrders());
	}

}
