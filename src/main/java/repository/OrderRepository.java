package repository;

import exception.IdAlreadyAssignedException;
import model.Order;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class OrderRepository {
    private final Map<Long, Order> orders = new ConcurrentHashMap<>();
    private final AtomicLong id = new AtomicLong();

    public void add(Order order) {
        if (order.getId() != null) {
            throw new IdAlreadyAssignedException("Order", order.getId());
        }
        order.assignId(id.incrementAndGet());
        orders.put(order.getId(), order);
    }

    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(orders.get(id));
    }

    public List<Order> findAll() {
        return orders.values().stream().toList();
    }
}
