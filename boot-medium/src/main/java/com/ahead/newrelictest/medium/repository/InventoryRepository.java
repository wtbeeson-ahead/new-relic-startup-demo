package com.ahead.newrelictest.medium.repository;

import com.ahead.newrelictest.medium.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

	Optional<Inventory> findByBookIdAndWarehouseId(Long bookId, Long warehouseId);

	List<Inventory> findByBookId(Long bookId);

	List<Inventory> findByWarehouseId(Long warehouseId);

	@Query("SELECT i FROM Inventory i WHERE i.quantityAvailable <= i.reorderPoint")
	List<Inventory> findLowStockItems();

	@Query("SELECT i FROM Inventory i WHERE i.warehouse.id = :warehouseId AND i.quantityAvailable <= i.reorderPoint")
	List<Inventory> findLowStockItemsByWarehouse(@Param("warehouseId") Long warehouseId);
}
