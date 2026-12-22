package model;

import exception.IdAlreadyAssignedException;
import exception.InvalidOrderStateException;
import lombok.Getter;
import lombok.ToString;
import model.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;


/**
 * Order placed by a customer.
 * A new order has the status NEW. The status changes only through the markAs... methods.
 */
@Getter
@ToString
public class Order {
    private Long id;
    private final Customer customer;
    private final List<CartItem> items;
    private final BigDecimal totalPrice;
    private volatile OrderStatus status;
    private final LocalDateTime createdAt;

    public Order(Customer customer, List<CartItem> items, BigDecimal totalPrice) {
        Objects.requireNonNull(customer, "Customer cannot be null");
        Objects.requireNonNull(items, "Order items cannot be null");

        if (items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
        this.customer = customer;
        this.items = List.copyOf(items);
        this.totalPrice = totalPrice;
        this.status = OrderStatus.NEW;
        this.createdAt = LocalDateTime.now();
    }

    public void assignId(Long id) {
        if (this.id != null) {
            throw new IdAlreadyAssignedException("Order", this.id);
        }
        this.id = id;
    }

    public synchronized void markAsProcessing() {
        if (status != OrderStatus.NEW) {
            throw new InvalidOrderStateException(status, OrderStatus.PROCESSING);
        }
        status = OrderStatus.PROCESSING;
    }

    public synchronized void markAsRejected() {
        if (status != OrderStatus.NEW && status != OrderStatus.PROCESSING) {
            throw new InvalidOrderStateException(status, OrderStatus.REJECTED);
        }
        status = OrderStatus.REJECTED;
    }

    public synchronized void markAsCompleted() {
        if (status != OrderStatus.PROCESSING) {
            throw new InvalidOrderStateException(status, OrderStatus.COMPLETED);
        }
        status = OrderStatus.COMPLETED;
    }
}
