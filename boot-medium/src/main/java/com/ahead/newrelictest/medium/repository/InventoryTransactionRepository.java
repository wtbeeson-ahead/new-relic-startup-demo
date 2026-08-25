package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.InventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {

	List<InventoryTransaction> findByInventoryIdOrderByTransactionDateDesc(Long inventoryId);

	@Query("SELECT t FROM InventoryTransaction t WHERE t.inventory.book.id = :bookId ORDER BY t.transactionDate DESC")
	List<InventoryTransaction> findByBookId(@Param("bookId") Long bookId);

	List<InventoryTransaction> findByTransactionDateBetween(LocalDateTime start, LocalDateTime end);
}
