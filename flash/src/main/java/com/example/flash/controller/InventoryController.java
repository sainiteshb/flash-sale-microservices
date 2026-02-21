package com.example.flash.controller;

import com.example.flash.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService){
        this.inventoryService = inventoryService;
    }

    @PostMapping("/buy")
    public ResponseEntity<String> buyProduct(@RequestParam Long productId, @RequestParam int quantity){
        try{
            String result = inventoryService.buyProduct(productId,quantity);
            return ResponseEntity.ok(result);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
