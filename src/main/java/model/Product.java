package model;

import exception.IdAlreadyAssignedException;
import exception.NoAvailableQuantityException;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;

@EqualsAndHashCode()
@Getter
@ToString
public abstract class Product {
    private Long id;
    private final String name;
    private final BigDecimal basePrice;
    @EqualsAndHashCode.Exclude
    private int availableQuantity;

    public Product(String name, BigDecimal basePrice, int availableQuantity) {
        validate(name, basePrice, availableQuantity);
        this.name = name;
        this.basePrice = basePrice;
        this.availableQuantity = availableQuantity;
    }

    public void assignId(Long id) {
        if (this.id != null) {
            throw new IdAlreadyAssignedException(getName(), this.id);
        }
        this.id = id;
    }

    private void validate(String name, BigDecimal price, int availableQuantity) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be null or blank");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be null or negative");
        }
        if (availableQuantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
    }

    public void decreaseStock(int quantity) {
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
