package model;

import exception.IdAlreadyAssignedException;
import exception.InvalidOrderStateException;
import model.enums.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class OrderTest {
    private Customer customer;
    private CartItem cartItem;
    private Order order;

    @BeforeEach
    void setUp() {
        customer = new Customer("a", "aa", "aaa", "a");
        cartItem = new CartItem(new Electronics("Mouse", BigDecimal.valueOf(100), 9), 1);
        order = new Order(customer, List.of(cartItem), BigDecimal.valueOf(100));
    }

    @Test
    void shouldThrowExceptionWhenCustomerIsNull() {
        assertThatThrownBy(() -> new Order(null, List.of(), BigDecimal.valueOf(100)))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Customer cannot be null");
    }

    @Test
    void shouldThrowExceptionWhenListOfCartItemsIsNull() {
        Customer customer = new Customer("a", "aa", "aaa", "a");

        assertThatThrownBy(() -> new Order(customer, null, BigDecimal.valueOf(100)))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Order items cannot be null");
    }

    @Test
    void shouldThrowExceptionWhenListIsEmpty() {
        Customer customer = new Customer("a", "aa", "aaa", "a");

        assertThatThrownBy(() -> new Order(customer, List.of(), BigDecimal.valueOf(100)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Order must contain at least one item");
    }

    @Test
    void shouldThrowExceptionWhenIdAssignedTwice() {
        order.assignId(1L);

        assertThatThrownBy(() -> order.assignId(2L))
                .isInstanceOf(IdAlreadyAssignedException.class);

        assertThat(order.getId())
                .isEqualTo(1L);
    }

    @Test
    void shouldStartWithStatusNew() {
        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.NEW);
    }

    @Test
    void shouldChangeStatusToProcessingWhenOrderIsNew() {
        order.markAsProcessing();

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.PROCESSING);
    }

    @Test
    void shouldChangeStatusToCompletedWhenOrderIsProcessing() {
        order.markAsProcessing();
        order.markAsCompleted();

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.COMPLETED);
    }

    @Test
    void shouldChangeStatusToRejectedWhenOrderIsProcessing() {
        order.markAsProcessing();
        order.markAsRejected();

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.REJECTED);
    }

    @Test
    void shouldThrowExceptionWhenMarkingAsProcessingTwice() {
        order.markAsProcessing();

        assertThatThrownBy(() -> order.markAsProcessing())
                .isInstanceOf(InvalidOrderStateException.class);

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.PROCESSING);
    }

    @Test
    void shouldThrowExceptionWhenMarkingAsCompletedFromNew() {
        assertThatThrownBy(() -> order.markAsCompleted())
                .isInstanceOf(InvalidOrderStateException.class);

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.NEW);
    }

    @Test
    void shouldThrowExceptionWhenMarkingAsRejectedAfterCompleted() {
        order.markAsProcessing();
        order.markAsCompleted();

        assertThatThrownBy(() -> order.markAsRejected())
                .isInstanceOf(InvalidOrderStateException.class);

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.COMPLETED);
    }
}
