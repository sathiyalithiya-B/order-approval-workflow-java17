package com.example.order.application.port;
import com.example.order.domain.OrderEvent;
public interface NotificationPort { void publish(OrderEvent event); }
