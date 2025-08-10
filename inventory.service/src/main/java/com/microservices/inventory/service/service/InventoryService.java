package com.microservices.inventory.service.service;

import com.microservices.inventory.service.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final InventoryRepository inventoryRepository;

    public boolean isInStock(String code,Integer quantity){
        return inventoryRepository.existsByCodeAndQuantityIsGreaterThanEqual(code,quantity);
    }
}
