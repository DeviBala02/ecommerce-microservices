package com.portfolio.inventoryservice.event;

public record OrderCreatedEvent(
        Long orderId,
        String productName,
        Integer quantity,
        String customerEmail
) {
}
