package com.portfolio.notificationservice.kafka;

import com.portfolio.notificationservice.event.OrderCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class OrderEventConsumer {

    @KafkaListener(topics = "order-created", groupId = "notification-service-group")
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Sending confirmation to {} for order #{} ({} x {})",
                event.customerEmail(), event.orderId(), event.quantity(), event.productName());
    }
}
