package com.example.order.adapter.memory;
import com.example.order.application.port.NotificationPort;
import com.example.order.domain.OrderEvent;
import java.util.*;
public class InMemoryNotificationAdapter implements NotificationPort {
    private final List<OrderEvent> published = new ArrayList<>();
    public void publish(OrderEvent event) { published.add(event); }
    public List<OrderEvent> publishedEvents() { return List.copyOf(published); }
}
