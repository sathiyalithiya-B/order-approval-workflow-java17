package com.example.order.domain;
import java.time.Instant;
import java.util.UUID;
public sealed interface OrderEvent permits OrderConfirmed, PaymentRecorded, OrderCancelled {
    UUID orderId();
    Instant occurredAt();
}
