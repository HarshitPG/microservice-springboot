package com.microservices.inventory.service.repository;

import com.microservices.inventory.service.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryRepository extends JpaRepository<Inventory,Long> {
    boolean existsByCodeAndQuantityIsGreaterThanEqual(String code,Integer quantity);
}
