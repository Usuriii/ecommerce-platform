package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

public class CartTest {
    private static final Product DUMMY_PRODUCT
            = new Electronics("Mouse", BigDecimal.valueOf(100), 5);
    
    private Cart cart;

    @BeforeEach
    void setUp(){
        cart = new Cart();
    }

    @Test
    void shouldAddProductToCart() {
        cart.add(DUMMY_PRODUCT, 2);

        assertThat(cart.getItems())
                .hasSize(1);
        assertThat(cart.getItems().get(0).getQuantity())
                .isEqualTo(2);
    }

    @Test
    void shouldIncreaseQuantityWhenSameProductIsAddedAgain() {
        cart.add(DUMMY_PRODUCT, 2);
        cart.add(DUMMY_PRODUCT, 3);

        assertThat(cart.getItems())
                .hasSize(1);
        assertThat(cart.getItems().get(0).getQuantity())
                .isEqualTo(5);
    }

    @Test
    void shouldCalculateTotalPrice() {
        cart.add(DUMMY_PRODUCT, 2);

        assertThat(cart.getTotalPrice())
                .isEqualByComparingTo("200");
    }

    @Test
    void shouldRemoveProductFromCart() {
        cart.add(DUMMY_PRODUCT, 2);

        cart.remove(DUMMY_PRODUCT);

        assertThat(cart.getItems())
                .isEmpty();
    }

    @Test
    void shouldClearCart() {
        cart.add(DUMMY_PRODUCT, 2);

        cart.clear();

        assertThat(cart.getItems())
                .isEmpty();
        assertThat(cart.getTotalPrice())
                .isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void shouldThrowExceptionWhenProductIsNull() {
        assertThatThrownBy(() -> cart.add(null, 2))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowExceptionWhenQuantityIsZero() {
        assertThatThrownBy(() -> cart.add(DUMMY_PRODUCT, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowExceptionWhenQuantityIsNegative() {
        assertThatThrownBy(() -> cart.add(DUMMY_PRODUCT, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldReturnTotalQuantityByProductId() {
        DUMMY_PRODUCT.assignId(1L);

        cart.add(DUMMY_PRODUCT, 2);
        cart.add(DUMMY_PRODUCT, 3);

        assertThat(cart.getQuantityByProductId(1L))
                .isEqualTo(5);
    }
}
