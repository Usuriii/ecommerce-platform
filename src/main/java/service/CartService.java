package service;

import exception.EmptyCartException;
import exception.InvalidPromoCodeException;
import exception.NoAvailableQuantityException;
import lombok.RequiredArgsConstructor;
import model.*;
import repository.OrderRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

@RequiredArgsConstructor
public class CartService {
    private final Cart cart;
    private final ProductService productService;
    private final OrderRepository orderRepository;
    private BigDecimal discountRate = BigDecimal.ZERO;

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
        return cart.getTotalPrice()
                .subtract(cart.getTotalPrice().multiply(discountRate))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public void remove(Product product) {
        cart.remove(product);
    }

    public void clear() {
        cart.clear();
        discountRate = BigDecimal.ZERO;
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

        Order order = new Order(customer, cart.getItems(), getTotalPrice());
        orderRepository.add(order);
        cart.clear();
        discountRate = BigDecimal.ZERO;
        return order;
    }

    public void applyPromoCode(String promoCode) {
        Objects.requireNonNull(promoCode, "Promo code cannot be null");
        if (promoCode.trim().equalsIgnoreCase("XMAS")) {
            discountRate = BigDecimal.valueOf(0.10);
        } else {
            throw new InvalidPromoCodeException(promoCode);
        }
    }

    private void validateStock(Long productId, int requestedTotal) {
        Product catalogProduct = productService.getProductById(productId);

        if (requestedTotal > catalogProduct.getAvailableQuantity()) {
            throw new NoAvailableQuantityException(catalogProduct.getName(), catalogProduct.getAvailableQuantity(), requestedTotal);
        }
    }
}
