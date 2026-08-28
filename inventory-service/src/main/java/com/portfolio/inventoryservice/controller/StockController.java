package com.portfolio.inventoryservice.controller;

import com.portfolio.inventoryservice.entity.Stock;
import com.portfolio.inventoryservice.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/stock")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;
    @GetMapping("/{productName}")
    public ResponseEntity<Stock> getStock(@PathVariable String productName) {
        return ResponseEntity.ok(stockService.getStockByProductName(productName));
    }
}
