package model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class CartItemTest {
    private static final Product DUMMY_PRODUCT
            = new Electronics("Mouse", BigDecimal.valueOf(1000), 5);

    @Test
    void shouldCreateCartItem() {
        CartItem item = new CartItem(DUMMY_PRODUCT, 1);

        assertThat(item.getProduct())
                .isEqualTo(DUMMY_PRODUCT);
        assertThat(item.getQuantity())
                .isEqualTo(1);
    }

    @Test
    void shouldCalculateSummaryPrice() {
        CartItem item = new CartItem(DUMMY_PRODUCT, 1);

        assertThat(item.summaryPrice())
                .isEqualByComparingTo("1000");
    }

    @Test
    void shouldThrowExceptionWhenProductIsNull() {
        assertThatThrownBy(() -> new CartItem(null, 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowExceptionWhenQuantityIsZero() {
        assertThatThrownBy(() -> new CartItem(DUMMY_PRODUCT, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowExceptionWhenQuantityIsNegative() {
        assertThatThrownBy(() -> new CartItem(DUMMY_PRODUCT, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
