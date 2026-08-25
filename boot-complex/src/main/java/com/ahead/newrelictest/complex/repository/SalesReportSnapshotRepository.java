package com.ahead.newrelictest.complex.repository;

import com.ahead.newrelictest.complex.entity.SalesReportSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SalesReportSnapshotRepository extends JpaRepository<SalesReportSnapshot, Long> {

	List<SalesReportSnapshot> findByPeriodTypeOrderByPeriodStartDesc(SalesReportSnapshot.PeriodType periodType);

}
