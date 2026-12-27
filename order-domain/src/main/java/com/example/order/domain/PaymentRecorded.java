package com.example.order.domain;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
public record PaymentRecorded(UUID orderId, BigDecimal amount, Instant occurredAt) implements OrderEvent {}
