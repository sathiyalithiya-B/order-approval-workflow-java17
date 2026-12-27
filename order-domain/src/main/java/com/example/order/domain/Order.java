package com.example.order.domain;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.*;

public final class Order {
    private final UUID id;
    private final List<OrderLine> lines = new ArrayList<>();
    private final List<OrderEvent> events = new ArrayList<>();
    private OrderState state = OrderState.DRAFT;
    private BigDecimal amountPaid = BigDecimal.ZERO;

    private Order(UUID id) { this.id = Objects.requireNonNull(id); }
    public static Order create() { return new Order(UUID.randomUUID()); }
    public static Order restore(UUID id, List<OrderLine> lines, OrderState state, BigDecimal amountPaid) {
        Order order = new Order(id);
        order.lines.addAll(lines);
        order.state = Objects.requireNonNull(state);
        order.amountPaid = Objects.requireNonNull(amountPaid);
        return order;
    }
    public void addLine(OrderLine line) {
        requireState(OrderState.DRAFT);
        lines.add(Objects.requireNonNull(line));
    }
    public void confirm(Clock clock) {
        requireState(OrderState.DRAFT);
        if (lines.isEmpty()) throw new IllegalStateException("An order must contain at least one line before confirmation.");
        state = OrderState.CONFIRMED;
        events.add(new OrderConfirmed(id, Instant.now(clock)));
    }
    public void recordPayment(BigDecimal amount, Clock clock) {
        if (state == OrderState.CANCELLED) throw new IllegalStateException("A cancelled order cannot be paid.");
        if (state != OrderState.CONFIRMED) throw new IllegalStateException("Only a confirmed order can be paid.");
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Payment must be positive.");
        if (amountPaid.add(amount).compareTo(total()) > 0) throw new IllegalArgumentException("Payment exceeds order total.");
        amountPaid = amountPaid.add(amount);
        if (amountPaid.compareTo(total()) == 0) state = OrderState.PAID;
        events.add(new PaymentRecorded(id, amount, Instant.now(clock)));
    }
    public void cancel(String reason, Clock clock) {
        if (state == OrderState.PAID) throw new IllegalStateException("A paid order cannot be cancelled.");
        if (state == OrderState.CANCELLED) throw new IllegalStateException("Order is already cancelled.");
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("Cancellation reason is required.");
        state = OrderState.CANCELLED;
        events.add(new OrderCancelled(id, reason, Instant.now(clock)));
    }
    private void requireState(OrderState expected) {
        if (state != expected) throw new IllegalStateException("Expected state " + expected + " but was " + state);
    }
    public BigDecimal total() {
        return lines.stream().map(OrderLine::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public UUID id() { return id; }
    public List<OrderLine> lines() { return List.copyOf(lines); }
    public OrderState state() { return state; }
    public BigDecimal amountPaid() { return amountPaid; }
    public List<OrderEvent> pullEvents() {
        List<OrderEvent> copy = List.copyOf(events); events.clear(); return copy;
    }
}
