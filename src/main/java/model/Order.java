package model;

import lombok.Getter;
import lombok.ToString;
import model.enums.OrderStatus;

import java.math.BigDecimal;
import java.util.List;

@Getter
@ToString
public class Order {
    private Long id;
    private final Customer customer;
    private final List<CartItem> items;
    private final BigDecimal totalPrice;
    private OrderStatus status;

    public Order(Customer customer, List<CartItem> items, BigDecimal totalPrice) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Cart items cannot be null or empty");
        }
        this.customer = customer;
        this.items = List.copyOf(items);
        this.totalPrice = totalPrice;
        this.status = OrderStatus.NEW;
    }

    public void assignId(Long id) {
        if (this.id != null) {
            throw new IllegalArgumentException("Order with this ID already exist");
        }
        this.id = id;
    }

    public void markAsProcessing() {
        if (status != OrderStatus.NEW) {
            throw new IllegalStateException("Order status can only change from NEW to PROCESSING");
        }
        status = OrderStatus.PROCESSING;
    }

    public void markAsRejected() {
        if (status != OrderStatus.NEW && status != OrderStatus.PROCESSING) {
            throw new IllegalStateException("Order status can only change from NEW to REJECTED");
        }
        status = OrderStatus.REJECTED;
    }

    public void markAsCompleted() {
        if (status != OrderStatus.PROCESSING) {
            throw new IllegalArgumentException("Order status can only change from PROCESSING to COMPLETED");
        }
        status = OrderStatus.COMPLETED;
    }
}
