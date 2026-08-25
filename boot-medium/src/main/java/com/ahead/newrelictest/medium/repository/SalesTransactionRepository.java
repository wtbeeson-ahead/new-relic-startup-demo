package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.SalesTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface SalesTransactionRepository extends JpaRepository<SalesTransaction, Long> {

	List<SalesTransaction> findByTransactionDateBetween(LocalDateTime start, LocalDateTime end);

	List<SalesTransaction> findByBookId(Long bookId);

	List<SalesTransaction> findByWarehouseId(Long warehouseId);

	@Query("SELECT SUM(st.totalAmount) FROM SalesTransaction st " +
			"WHERE st.transactionDate BETWEEN :start AND :end")
	BigDecimal sumRevenueByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

	@Query("SELECT st.book.id, st.book.title, SUM(st.quantity) as totalQuantity, SUM(st.totalAmount) as totalRevenue " +
			"FROM SalesTransaction st " +
			"WHERE st.transactionDate BETWEEN :start AND :end " +
			"GROUP BY st.book.id, st.book.title " +
			"ORDER BY totalQuantity DESC")
	List<Object[]> findTopSellingBooks(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

	@Query("SELECT st.warehouse.id, st.warehouse.name, SUM(st.totalAmount) as totalRevenue " +
			"FROM SalesTransaction st " +
			"WHERE st.transactionDate BETWEEN :start AND :end " +
			"GROUP BY st.warehouse.id, st.warehouse.name " +
			"ORDER BY totalRevenue DESC")
	List<Object[]> findRevenueByWarehouse(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

	boolean existsByOrderCustomerIdAndBookId(Long customerId, Long bookId);
}
