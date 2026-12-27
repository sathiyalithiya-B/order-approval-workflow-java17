package com.example.order.adapter.console;
import com.example.order.adapter.memory.*;
import com.example.order.application.OrderService;
import com.example.order.domain.Order;
import java.math.BigDecimal;

public class OrderApplication {
    public static void main(String[] args) {
        var repository = new InMemoryOrderRepository();
        var notifications = new InMemoryNotificationAdapter();
        var service = new OrderService(repository, notifications, new SystemTimeProvider());
        var id = service.createOrder();
        service.addLine(id, "JAVA-BOOK", 2, new BigDecimal("450.00"));
        service.addLine(id, "NOTEBOOK", 1, new BigDecimal("80.00"));
        service.confirm(id);
        service.pay(id, new BigDecimal("980.00"));
        Order order = service.get(id);
        System.out.println("Order ID : " + order.id());
        System.out.println("State    : " + order.state());
        System.out.println("Total    : Rs. " + order.total());
        System.out.println("Paid     : Rs. " + order.amountPaid());
        System.out.println("Events   : " + notifications.publishedEvents().size());
    }
}
