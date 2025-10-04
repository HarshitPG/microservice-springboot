package com.microservices.inventory.service.service;

import com.microservices.inventory.service.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final InventoryRepository inventoryRepository;

    public boolean isInStock(String code,Integer quantity){
        return inventoryRepository.existsByCodeAndQuantityIsGreaterThanEqual(code,quantity);
    }
    
    @Transactional
    public boolean reduceInventory(String code, Integer quantity) {
        int updatedRows = inventoryRepository.reduceQuantity(code, quantity);
        return updatedRows > 0; // Returns true if inventory was successfully reduced
    }
}
