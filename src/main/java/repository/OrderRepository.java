package repository;

import exception.IdAlreadyAssignedException;
import model.Order;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Keeps orders in memory. It is thread-safe and gives each saved order a new ID starting from 1.
 */
public class OrderRepository {
    private final Map<Long, Order> orders = new ConcurrentHashMap<>();
    private final AtomicLong id = new AtomicLong();

    /**
     * Assigns a new ID to the order and saves it.
     *
     * @param order the order to save.
     * @throws NullPointerException when the order is null.
     * @throws IdAlreadyAssignedException when the order already has an ID.
     */
    public void add(Order order) {
        Objects.requireNonNull(order, "Order cannot be null");
        if (order.getId() != null) {
            throw new IdAlreadyAssignedException("Order", order.getId());
        }
        order.assignId(id.incrementAndGet());
        orders.put(order.getId(), order);
    }

    /**
     * Returns the order with the given ID, or an empty Optional.
     *
     * @param id ID of the order to find.
     * @return optional with the found order.
     */
    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(orders.get(id));
    }

    /**
     * Returns all saved orders.
     *
     * @return all orders.
     */
    public List<Order> findAll() {
        return orders.values().stream().toList();
    }
}
