package model;

import exception.IdAlreadyAssignedException;
import exception.NoAvailableQuantityException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ProductTest {

    private Product createProduct(int availableQuantity) {
        return new Electronics("Mouse", BigDecimal.valueOf(100), availableQuantity);
    }

    @Test
    void shouldCreateProductWithGivenNameAndQuantity() {
        Product product = createProduct(5);

        assertThat(product.getName())
                .isEqualTo("Mouse");
        assertThat(product.getAvailableQuantity())
                .isEqualTo(5);
        assertThat(product.getId())
                .isNull();
    }

    @Test
    void shouldAllowZeroQuantity() {
        Product product = createProduct(0);

        assertThat(product.getAvailableQuantity())
                .isZero();
    }

    @Test
    void shouldThrowExceptionWhenNameIsNull() {
        assertThatThrownBy(() -> new Electronics(null, BigDecimal.valueOf(100), 5))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowExceptionWhenNameIsBlank() {
        assertThatThrownBy(() -> new Electronics("   ", BigDecimal.valueOf(100), 5))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowExceptionWhenQuantityIsNegative() {
        assertThatThrownBy(() -> createProduct(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldAssignId() {
        Product product = createProduct(5);

        product.assignId(1L);

        assertThat(product.getId())
                .isEqualTo(1L);
    }

    @Test
    void shouldThrowExceptionWhenIdIsAssignedTwice() {
        Product product = createProduct(5);
        product.assignId(1L);

        assertThatThrownBy(() -> product.assignId(2L))
                .isInstanceOf(IdAlreadyAssignedException.class);

        assertThat(product.getId())
                .isEqualTo(1L);
    }

    @Test
    void shouldDecreaseStock() {
        Product product = createProduct(5);

        product.decreaseStock(2);

        assertThat(product.getAvailableQuantity())
                .isEqualTo(3);
    }

    @Test
    void shouldThrowExceptionWhenDecreasingMoreThanAvailable() {
        Product product = createProduct(5);

        assertThatThrownBy(() -> product.decreaseStock(6))
                .isInstanceOf(NoAvailableQuantityException.class);

        assertThat(product.getAvailableQuantity())
                .isEqualTo(5);
    }

    @Test
    void shouldThrowExceptionWhenDecreasingByZero() {
        Product product = createProduct(5);

        assertThatThrownBy(() -> product.decreaseStock(0))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(product.getAvailableQuantity())
                .isEqualTo(5);
    }

    @Test
    void shouldThrowExceptionWhenDecreasingByNegativeQuantity() {
        Product product = createProduct(5);

        assertThatThrownBy(() -> product.decreaseStock(-1))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(product.getAvailableQuantity())
                .isEqualTo(5);
    }



}
