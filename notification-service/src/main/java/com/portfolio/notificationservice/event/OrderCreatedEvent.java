package com.portfolio.notificationservice.event;

public record OrderCreatedEvent(
        Long orderId,
        String productName,
        Integer quantity,
        String customerEmail
) {
}
