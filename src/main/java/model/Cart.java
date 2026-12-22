package model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Holds the products chosen by the customer and the quantity of each of them.
 */
public class Cart {
    private final List<CartItem> cartItems = new ArrayList<>();

    /**
     * Adds the product to the cart. If the product is already there, its quantity is increased.
     *
     * @param product  the product to add.
     * @param quantity how many items to add.
     * @throws NullPointerException     when the product is null.
     * @throws IllegalArgumentException when the quantity is negative or zero.
     */
    public void add(Product product, int quantity) {
        Objects.requireNonNull(product, "Product cannot be null");

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity cannot be negative or zero");
        }

        cartItems.stream()
                .filter(item -> item.getProduct().equals(product))
                .findFirst()
                .ifPresentOrElse(item -> cartItems.set(cartItems.indexOf(item), new CartItem(product, item.getQuantity() + quantity)),
                        () -> cartItems.add(new CartItem(product, quantity)));
    }

    /**
     * Removes product from the cart.
     *
     * @param product the product to remove.
     */
    public void remove(Product product) {
        cartItems.removeIf(item -> item.getProduct().equals(product));
    }

    /**
     * Removes all products from the cart.
     */
    public void clear() {
        cartItems.clear();
    }

    /**
     * Returns the products in the cart.
     *
     * @return an unmodifiable copy of the cart items.
     */
    public List<CartItem> getItems() {
        return List.copyOf(cartItems);
    }

    /**
     * Returns the total price of all items in the cart.
     *
     * @return the sum of the prices of all items.
     */
    public BigDecimal getTotalPrice() {
        return cartItems.stream()
                .map(CartItem::summaryPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Returns how many items of the product with the given ID are in the cart.
     *
     * @param productId ID of the product.
     * @return the quantity.
     */
    public int getQuantityByProductId(Long productId) {
        return cartItems.stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .mapToInt(CartItem::getQuantity)
                .sum();
    }
}
