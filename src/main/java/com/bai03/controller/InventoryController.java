package com.bai03.controller;

import com.bai03.entity.Product;
import com.bai03.entity.WarehouseKeeper;
import com.bai03.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/products")
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.createProduct(product));
    }

    @PostMapping("/keepers")
    public ResponseEntity<WarehouseKeeper> createKeeper(@RequestBody WarehouseKeeper keeper) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.createKeeper(keeper));
    }

    @PostMapping("/inventory/import")
    public ResponseEntity<String> importInventory(
            @RequestParam String sku,
            @RequestParam Long quantity,
            @RequestParam Long keeperId) {
        inventoryService.importInventory(sku, quantity, keeperId);
        return ResponseEntity.ok("Nhập kho thành công");
    }

    @PostMapping("/inventory/export")
    public ResponseEntity<String> exportInventory(
            @RequestParam String sku,
            @RequestParam Long quantity,
            @RequestParam Long keeperId) {
        try {
            inventoryService.exportInventory(sku, quantity, keeperId);
            return ResponseEntity.ok("Xuất kho thành công");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/inventory/low-stock")
    public ResponseEntity<List<Product>> getLowStock() {
        return ResponseEntity.ok(inventoryService.getLowStockProducts());
    }
}
