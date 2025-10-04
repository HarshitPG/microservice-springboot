package com.microservices.inventory.service.repository;

import com.microservices.inventory.service.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InventoryRepository extends JpaRepository<Inventory,Long> {
    boolean existsByCodeAndQuantityIsGreaterThanEqual(String code,Integer quantity);
    
    @Modifying
    @Query("UPDATE Inventory i SET i.quantity = i.quantity - :quantity WHERE i.code = :code AND i.quantity >= :quantity")
    int reduceQuantity(@Param("code") String code, @Param("quantity") Integer quantity);
}
