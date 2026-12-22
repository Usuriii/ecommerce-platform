package repository;

import exception.IdAlreadyAssignedException;
import model.CartItem;
import model.Customer;
import model.Electronics;
import model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class OrderRepositoryTest {
    private OrderRepository orderRepository;

    @BeforeEach
    void setUp() {
        orderRepository = new OrderRepository();
    }

    private Order createOrder() {
        Customer customer = new Customer("a", "aa", "aaa", "a");
        CartItem cartItem = new CartItem(new Electronics("Mouse", BigDecimal.valueOf(100), 9), 1);
        return new Order(customer, List.of(cartItem), BigDecimal.valueOf(100));
    }

    @Test
    void shouldAssignIdWhenOrderIsAdded() {
        Order firstOrder = createOrder();
        Order secondOrder = createOrder();

        orderRepository.add(firstOrder);
        orderRepository.add(secondOrder);

        assertThat(firstOrder.getId())
                .isEqualTo(1);
        assertThat(secondOrder.getId())
                .isEqualTo(2);
    }

    @Test
    void shouldThrowExceptionWhenAddingNullOrder() {
        assertThatThrownBy(() -> orderRepository.add(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectOrderIfItAlreadyHasId() {
        Order order = createOrder();
        order.assignId(5L);

        assertThatThrownBy(() -> orderRepository.add(order))
                .isInstanceOf(IdAlreadyAssignedException.class);

        assertThat(orderRepository.findAll())
                .isEmpty();
    }

    @Test
    void shouldReturnExistingOrderById() {
        Order order = createOrder();
        orderRepository.add(order);

        assertThat(orderRepository.findById(order.getId()))
                .contains(order);
    }

    @Test
    void shouldReturnEmptyOptionalWhenOrderDoesNotExist() {
        assertThat(orderRepository.findById(99L))
                .isEmpty();
    }

    @Test
    void shouldReturnAllOrders() {
        Order firstOrder = createOrder();
        Order secondOrder = createOrder();
        orderRepository.add(firstOrder);
        orderRepository.add(secondOrder);

        assertThat(orderRepository.findAll())
                .containsExactlyInAnyOrder(firstOrder, secondOrder);
    }
}

