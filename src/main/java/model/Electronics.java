package model;

import java.math.BigDecimal;

public class Electronics extends Product {
    public Electronics(String name, BigDecimal price, int availableQuantity) {
        super(name, price, availableQuantity);
    }

    @Override
    public BigDecimal finalPrice() {
        return getPrice();
    }
}
