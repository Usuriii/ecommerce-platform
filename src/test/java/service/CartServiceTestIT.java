package service;

import exception.NoAvailableQuantityException;
import exception.ProductNotFoundException;
import model.Cart;
import model.CartItem;
import model.Electronics;
import model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class CartServiceTestIT {
    private Cart cart;
    private ProductRepository repository;
    private CartService service;
    private Product product;

    @BeforeEach
    void setUp() {
        cart = new Cart();
        repository = new ProductRepository();
        service = new CartService(cart, repository);
        product = new Electronics("Mouse", BigDecimal.valueOf(100), 5);

        repository.add(product);
    }

    @Test
    void shouldAddProductToCart() {
        service.add(product, 2);

        assertThat(service.getCartItems())
                .hasSize(1);
        assertThat(service.getCartItems().get(0).getQuantity())
                .isEqualTo(2);
    }

    @Test
    void shouldCalculateTotalPrice() {
        service.add(product, 2);

        assertThat(service.getTotalPrice())
                .isEqualByComparingTo("200");
    }

    @Test
    void shouldThrowExceptionWhenRequestedQuantityExceedsStock() {
        assertThatThrownBy(() -> service.add(product, 6))
                .isInstanceOf(NoAvailableQuantityException.class);
    }

    @Test
    void shouldCheckTotalQuantityWhenAddingSameProductAgain() {
        service.add(product, 3);

        assertThatThrownBy(() -> service.add(product, 3))
                .isInstanceOf(NoAvailableQuantityException.class);
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotExistInRepository() {
        Product unknowProduct = new Electronics("Monitor", BigDecimal.valueOf(500), 3);

        assertThatThrownBy(() -> service.add(unknowProduct, 1))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void shouldRemoveProductFromCart() {
        service.add(product, 1);

        service.remove(product);

        assertThat(service.getCartItems())
                .isEmpty();
    }

    @Test
    void shouldThrowExceptionWhenPlacingEmptyOrder() {
        assertThatThrownBy(() -> service.placeOrder())
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldReturnItemAndClearCartWhenOrderIsPlaced() {
        service.add(product, 3);

        List<CartItem> order = service.placeOrder();

        assertThat(order)
                .hasSize(1);
        assertThat(order.get(0).getQuantity())
                .isEqualTo(3);
        assertThat(service.getCartItems())
                .isEmpty();
    }
}
