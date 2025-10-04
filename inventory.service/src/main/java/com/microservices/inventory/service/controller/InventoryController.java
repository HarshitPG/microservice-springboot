package com.microservices.inventory.service.controller;

import com.microservices.inventory.service.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {
    private final InventoryService inventoryService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public boolean isInStack(@RequestParam String code,@RequestParam Integer quantity){
        return inventoryService.isInStock(code,quantity);
    }
    
    @PutMapping("/reduce")
    @ResponseStatus(HttpStatus.OK)
    public boolean reduceInventory(@RequestParam String code, @RequestParam Integer quantity) {
        return inventoryService.reduceInventory(code, quantity);
    }
}
