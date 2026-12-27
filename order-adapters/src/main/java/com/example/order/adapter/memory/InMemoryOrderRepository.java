package com.example.order.adapter.memory;
import com.example.order.application.port.OrderRepository;
import com.example.order.domain.*;
import java.util.*;
import java.math.BigDecimal;
public class InMemoryOrderRepository implements OrderRepository {
    private final Map<UUID, Order> store = new HashMap<>();
    public void save(Order order) {
        store.put(order.id(), Order.restore(order.id(), order.lines(), order.state(), order.amountPaid()));
    }
    public Optional<Order> findById(UUID id) {
        return Optional.ofNullable(store.get(id)).map(o -> Order.restore(o.id(), o.lines(), o.state(), o.amountPaid()));
    }
}
