package com.example.order.domain;
import java.time.Instant;
import java.util.UUID;
public record OrderCancelled(UUID orderId, String reason, Instant occurredAt) implements OrderEvent {}
