package model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public abstract class Product {
    private final Long id;
    private final String name;
    private final BigDecimal price;
    private int availableQuantity;

    public abstract BigDecimal finalPrice();
}
