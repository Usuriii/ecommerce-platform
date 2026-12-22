package model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Electronic device with a fixed price.
 */
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Getter
public class Electronics extends Product {
    private final BigDecimal price;

    public Electronics(String name, BigDecimal price, int availableQuantity) {
        super(name, availableQuantity);
        Objects.requireNonNull(price, "Price cannot be null");
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.price = price;
    }

    @Override
    public BigDecimal finalPrice() {
        return getPrice();
    }
}
