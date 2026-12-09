package model;

import lombok.ToString;

import java.math.BigDecimal;

@ToString
public class Electronics extends Product {
    public Electronics(String name, BigDecimal price, int availableQuantity) {
        super(name, price, availableQuantity);
    }

    @Override
    public BigDecimal finalPrice() {
        return getPrice();
    }
}
