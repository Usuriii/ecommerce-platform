package service;

import exception.EmptyCartException;
import exception.NoAvailableQuantityException;
import lombok.RequiredArgsConstructor;
import model.*;
import repository.OrderRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@RequiredArgsConstructor
public class CartService {
    private final Cart cart;
    private final ProductService productService;
    private final OrderRepository orderRepository;

    public void add(Product product, int quantity) {
        Objects.requireNonNull(product, "Product cannot be null");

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

    public void clear() {
        cart.clear();
    }

    public Order placeOrder(Customer customer) {
        Objects.requireNonNull(customer, "Customer cannot be null");

        if (cart.getItems().isEmpty()) {
            throw new EmptyCartException();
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
        Product catalogProduct = productService.getProductById(productId);

        if (requestedTotal > catalogProduct.getAvailableQuantity()) {
            throw new NoAvailableQuantityException(catalogProduct.getName(), catalogProduct.getAvailableQuantity(), requestedTotal);
        }
    }
}
