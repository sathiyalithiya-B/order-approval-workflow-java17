package com.example.order;
import com.example.order.adapter.memory.*;
import com.example.order.application.OrderService;
import com.example.order.domain.OrderState;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class OrderWorkflowTest {
    private InMemoryOrderRepository repository;
    private InMemoryNotificationAdapter notifications;
    private OrderService service;
    @BeforeEach void setup() {
        repository = new InMemoryOrderRepository();
        notifications = new InMemoryNotificationAdapter();
        service = new OrderService(repository, notifications, new SystemTimeProvider());
    }
    @Test void confirmsAndPaysAnOrder() {
        var id = service.createOrder();
        service.addLine(id, "P1", 2, new BigDecimal("50.00"));
        service.confirm(id);
        service.pay(id, new BigDecimal("100.00"));
        assertEquals(OrderState.PAID, service.get(id).state());
        assertEquals(2, notifications.publishedEvents().size());
    }
    @Test void cannotConfirmAnEmptyOrder() {
        var id = service.createOrder();
        assertThrows(IllegalStateException.class, () -> service.confirm(id));
    }
    @Test void quantityMustBePositive() {
        var id = service.createOrder();
        assertThrows(IllegalArgumentException.class, () -> service.addLine(id, "P1", 0, new BigDecimal("10")));
    }
    @Test void cancelledOrderCannotBePaid() {
        var id = service.createOrder();
        service.addLine(id, "P1", 1, new BigDecimal("10"));
        service.confirm(id);
        service.cancel(id, "Customer request");
        assertThrows(IllegalStateException.class, () -> service.pay(id, new BigDecimal("10")));
    }
    @Test void paidOrderCannotReturnToDraftOrBeCancelled() {
        var id = service.createOrder();
        service.addLine(id, "P1", 1, new BigDecimal("10"));
        service.confirm(id);
        service.pay(id, new BigDecimal("10"));
        assertThrows(IllegalStateException.class, () -> service.cancel(id, "Too late"));
    }
}
