package com.portfolio.inventoryservice.service;

import com.portfolio.inventoryservice.entity.Stock;
import com.portfolio.inventoryservice.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class StockService {

    private final StockRepository stockRepository;
    @Cacheable(value = "stock", key = "#productName")
    public Stock getStockByProductName(String productName) {
        log.info("Cache MISS - fetching '{}' from MySQL", productName);
        return stockRepository.findByProductNameIgnoreCase(productName)
                .orElse(Stock.builder().productName(productName).quantityAvailable(0).build());
    }


    @CacheEvict(value = "stock", key = "#stock.productName")
    public Stock save(Stock stock) {
        return stockRepository.save(stock);
    }
}
