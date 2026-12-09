package service;

import exception.NoAvailableQuantityException;
import exception.ProductNotFoundException;
import lombok.RequiredArgsConstructor;
import model.*;
import repository.OrderRepository;
import repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

@RequiredArgsConstructor
public class CartService {
    private final Cart cart;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public void add(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity cannot be negative or zero");
        }

        validateStock(product.getId(), (cart.getQuantityByProductId(product.getId()) + quantity));

        cart.add(product, quantity);
    }

    public List<CartItem> getCartItems() {
        return cart.getItems();
    }

    public BigDecimal getTotalPrice() {
        return cart.getTotalPrice();
    }

    public void remove(Product product) {
        cart.remove(product);
    }

    public Order placeOrder(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }
        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }

        cart.getItems().stream()
                .map(item -> item.getProduct().getId())
                .distinct()
                .forEach(id -> validateStock(id, cart.getQuantityByProductId(id)));

        Order order = new Order(customer, cart.getItems(), cart.getTotalPrice());
        orderRepository.add(order);
        cart.clear();
        return order;
    }

    private void validateStock(Long productId, int requestedTotal) {
        Product catalogProduct = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        if (requestedTotal > catalogProduct.getAvailableQuantity()) {
            throw new NoAvailableQuantityException(catalogProduct.getName(), catalogProduct.getAvailableQuantity(), requestedTotal);
        }
    }
}
