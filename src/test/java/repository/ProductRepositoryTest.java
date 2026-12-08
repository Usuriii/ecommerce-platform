package repository;

import exception.ProductNotFoundException;
import model.Electronics;
import model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class ProductRepositoryTest {
    private ProductRepository repository;
    private Product product;

    @BeforeEach
    void setUp() {
        repository = new ProductRepository();
        product = new Electronics("Mouse", BigDecimal.valueOf(100), 5);
    }

    @Test
    void shouldAssignIdAutomaticallyWhenProductIsAdded() {
        Product secondProduct = new Electronics("Keyboard", BigDecimal.valueOf(500), 10);

        repository.add(product);
        repository.add(secondProduct);

        assertThat(product.getId())
                .isEqualTo(1L);
        assertThat(secondProduct.getId())
                .isEqualTo(2L);
    }

    @Test
    void shouldAddProductToCatalog() {
        repository.add(product);

        assertThat(repository.findById(product.getId()))
                .contains(product);
    }

    @Test
    void shouldReturnEmptyOptionalWhenProductDoesNotExist() {
        assertThat(repository.findById(222L))
                .isEmpty();
    }

    @Test
    void shouldDeleteProduct() {
        repository.add(product);

        repository.delete(product.getId());

        assertThat(repository.findById(product.getId()))
                .isEmpty();
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingProduct() {
        assertThatThrownBy(() -> repository.delete(22L))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void shouldUpdateExistingProduct() {
        repository.add(product);

        Product updatedProduct = new Electronics("Monitor", BigDecimal.valueOf(1500), 5);
        updatedProduct.assignId(product.getId());

        repository.update(updatedProduct);

        assertThat(repository.findById(product.getId()))
                .contains(updatedProduct);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingProduct() {
        product.assignId(22L);

        assertThatThrownBy(() -> repository.update(product))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void shouldRejectProductIfAlreadyHaveId() {
        repository.add(product);

        assertThatThrownBy(() -> repository.add(product))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(repository.findAll())
                .hasSize(1);
    }


}
