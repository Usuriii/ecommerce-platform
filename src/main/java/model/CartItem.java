package model;

import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * One line of the cart: a product and how many items of it.
 */
@Getter
@ToString
public class CartItem {
    private final Product product;
    private final int quantity;

    /**
     * Creates a cart item.
     *
     * @param product  the product.
     * @param quantity how many items, must be greater than zero.
     * @throws NullPointerException     when the product is null.
     * @throws IllegalArgumentException when the quantity is negative or zero.
     */
    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;

        Objects.requireNonNull(product, "Product cannot be null");

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity cannot be negative or zero");
        }
    }

    /**
     * Returns price of product times quantity.
     *
     * @return the price.
     */
    public BigDecimal summaryPrice() {
        return product.finalPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
