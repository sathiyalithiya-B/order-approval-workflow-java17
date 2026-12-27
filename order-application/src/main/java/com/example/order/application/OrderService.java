package com.example.order.application;
import com.example.order.application.port.*;
import com.example.order.domain.*;
import java.math.BigDecimal;
import java.util.UUID;

public class OrderService {
    private final OrderRepository repository;
    private final NotificationPort notifications;
    private final TimeProvider time;
    public OrderService(OrderRepository repository, NotificationPort notifications, TimeProvider time) {
        this.repository = repository; this.notifications = notifications; this.time = time;
    }
    public UUID createOrder() {
        Order order = Order.create(); repository.save(order); return order.id();
    }
    public void addLine(UUID id, String productId, int quantity, BigDecimal unitPrice) {
        Order order = load(id); order.addLine(new OrderLine(productId, quantity, unitPrice)); repository.save(order);
    }
    public void confirm(UUID id) { Order order = load(id); order.confirm(time.clock()); saveAndPublish(order); }
    public void pay(UUID id, BigDecimal amount) { Order order = load(id); order.recordPayment(amount, time.clock()); saveAndPublish(order); }
    public void cancel(UUID id, String reason) { Order order = load(id); order.cancel(reason, time.clock()); saveAndPublish(order); }
    public Order get(UUID id) { return load(id); }
    private Order load(UUID id) { return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Order not found: " + id)); }
    private void saveAndPublish(Order order) {
        repository.save(order);
        for (OrderEvent event : order.pullEvents()) notifications.publish(event);
    }
}
