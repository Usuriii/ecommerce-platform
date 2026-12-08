package model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Cart {
    private final List<CartItem> cartItems = new ArrayList<>();

    public void add(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity cannot be negative or zero");
        }

        cartItems.stream()
                .filter(item -> item.getProduct().equals(product))
                .findFirst()
                .ifPresentOrElse(item -> cartItems.set(cartItems.indexOf(item), new CartItem(product, item.getQuantity() + quantity)),
                        () -> cartItems.add(new CartItem(product, quantity)));
    }

    public void remove(Product product) {
        cartItems.removeIf(item -> item.getProduct().equals(product));
    }

    public void clear() {
        cartItems.clear();
    }

    public List<CartItem> getItems() {
        return List.copyOf(cartItems);
    }

    public BigDecimal getTotalPrice() {
        return cartItems.stream()
                .map(CartItem::summaryPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getQuantityByProductId(Long productId) {
        return cartItems.stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .mapToInt(CartItem::getQuantity)
                .sum();
    }
}
