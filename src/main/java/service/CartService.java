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

/**
 * Manages the shopping cart: adding and removing products, promo code discount and placing orders.
 */
@RequiredArgsConstructor
public class CartService {
    private final Cart cart;
    private final ProductService productService;
    private final OrderRepository orderRepository;
    private BigDecimal discountRate = BigDecimal.ZERO;

    /**
     * Adds product to the cart if there is enough of it in stock.
     *
     * @param product  product to add.
     * @param quantity how many items to add, must be greater than zero.
     * @throws NoAvailableQuantityException when total quantity in cart will be greater than in stock.
     */
    public void add(Product product, int quantity) {
        Objects.requireNonNull(product, "Product cannot be null");

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity cannot be negative or zero");
        }

        validateStock(product.getId(), (cart.getQuantityByProductId(product.getId()) + quantity));

        cart.add(product, quantity);
    }

    /**
     * Returns the products currently in the cart.
     *
     * @return products from cart.
     */
    public List<CartItem> getCartItems() {
        return cart.getItems();
    }

    /**
     * Returns the total price of the cart with the promo code discount applied.
     *
     * @return total price.
     */
    public BigDecimal getTotalPrice() {
        return cart.getTotalPrice()
                .subtract(cart.getTotalPrice().multiply(discountRate))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Returns the amount taken off the total price by the promo code, or zero when there is no discount.
     *
     * @return the discount amount.
     */
    public BigDecimal getDiscount() {
        return cart.getTotalPrice().subtract(getTotalPrice());
    }

    /**
     * Removes the product from the cart.
     *
     * @param product product to remove.
     */
    public void remove(Product product) {
        cart.remove(product);
    }

    /**
     * Removes all products from the cart and resets the promo code discount.
     */
    public void clear() {
        cart.clear();
        discountRate = BigDecimal.ZERO;
    }

    /**
     * Creates an order from the cart using the discounted total price, then clears the cart and the discount.
     *
     * @param customer the customer who places the order.
     * @return the created order
     * @throws EmptyCartException           when the cart is empty.
     * @throws NoAvailableQuantityException when there is not enough stock.
     */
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

    /**
     * Applies the promo code. Only XMAS is supported.
     *
     * @param promoCode the promo code entered by the customer.
     * @throws InvalidPromoCodeException for an unknown code.
     */
    public void applyPromoCode(String promoCode) {
        Objects.requireNonNull(promoCode, "Promo code cannot be null");
        if (promoCode.trim().equalsIgnoreCase("XMAS")) {
            discountRate = BigDecimal.valueOf(0.10);
        } else {
            throw new InvalidPromoCodeException(promoCode);
        }
    }

    /**
     * Checks that the requested quantity of the product is available in stock.
     *
     * @param productId      ID of product to check.
     * @param requestedTotal total quantity of this product that is requested.
     * @throws NoAvailableQuantityException when the requested quantity is higher than the stock.
     */
    private void validateStock(Long productId, int requestedTotal) {
        Product catalogProduct = productService.getProductById(productId);

        if (requestedTotal > catalogProduct.getAvailableQuantity()) {
            throw new NoAvailableQuantityException(catalogProduct.getName(), catalogProduct.getAvailableQuantity(), requestedTotal);
        }
    }
}
