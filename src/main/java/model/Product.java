package model;

import exception.IdAlreadyAssignedException;
import exception.NoAvailableQuantityException;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;


/**
 * Base class of all products in the shop. It keeps the ID, the name and the quantity in stock.
 */
@EqualsAndHashCode()
@Getter
@ToString
public abstract class Product {
    @ToString.Exclude
    private Long id;
    private final String name;
    @EqualsAndHashCode.Exclude
    private volatile int availableQuantity;

    public Product(String name, int availableQuantity) {
        validate(name, availableQuantity);
        this.name = name;
        this.availableQuantity = availableQuantity;
    }

    public void assignId(Long id) {
        if (this.id != null) {
            throw new IdAlreadyAssignedException(getName(), this.id);
        }
        this.id = id;
    }

    private void validate(String name, int availableQuantity) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be null or blank");
        }
        if (availableQuantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
    }

    public synchronized void decreaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Requested quantity cannot be negative or zero");
        }
        if (quantity > availableQuantity) {
            throw new NoAvailableQuantityException(name, availableQuantity, quantity);
        }
        availableQuantity -= quantity;
    }

    public abstract BigDecimal finalPrice();
}
