package model;

import java.math.BigDecimal;

public class Electronics extends Product {
    public Electronics(Long id, String name, BigDecimal price, int availableQuantity) {
        super(id, name, price, availableQuantity);
    }

    @Override
    public BigDecimal finalPrice() {
        return getPrice();
    }
}
