package com.portfolio.inventoryservice.kafka;

import com.portfolio.inventoryservice.entity.Stock;
import com.portfolio.inventoryservice.event.OrderCreatedEvent;
import com.portfolio.inventoryservice.service.StockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {

    private final StockService stockService;

    @KafkaListener(topics = "order-created", groupId = "inventory-service-group")
    @Transactional
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent: {}", event);

        Stock stock = stockService.getStockByProductName(event.productName());

        int updatedQuantity = stock.getQuantityAvailable() - event.quantity();
        stock.setQuantityAvailable(Math.max(updatedQuantity, 0));

        stockService.save(stock);
        log.info("Updated stock for '{}': {} units remaining", event.productName(), stock.getQuantityAvailable());
    }
}
