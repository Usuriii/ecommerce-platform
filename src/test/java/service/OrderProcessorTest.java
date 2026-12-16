package service;

import exception.InvalidOrderStateException;
import exception.NoAvailableQuantityException;
import exception.OrderProcessingException;
import model.CartItem;
import model.Customer;
import model.Electronics;
import model.Order;
import model.enums.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderProcessorTest {
    private static final String INVOICE = "INVOICE";

    private OrderProcessor orderProcessor;
    private Customer customer;
    private Electronics mouse;
    private Electronics keyboard;

    @Mock
    private ProductService productService;

    @Mock
    private InvoiceGenerator invoiceGenerator;

    @BeforeEach
    void setUp() {
        orderProcessor = new OrderProcessor(productService, invoiceGenerator);
        customer = new Customer("Jan", "Kowalski", "aaa@o2.pl", "niewiem 12-222");

        mouse = new Electronics("mouse", BigDecimal.valueOf(100), 10);
        mouse.assignId(1L);

        keyboard = new Electronics("keyboard", BigDecimal.valueOf(200), 1);
        keyboard.assignId(2L);
    }

    @Test
    void shouldCompleteOrderAndDecreaseStock() {
        Order order = newOrder(new CartItem(mouse, 3));
        when(invoiceGenerator.generate(order))
                .thenReturn(INVOICE);
        when(productService.getProductById(1L))
                .thenReturn(mouse);

        String invoice = orderProcessor.processOrder(order);

        assertThat(invoice)
                .isEqualTo(INVOICE);
        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.COMPLETED);
        assertThat(mouse.getAvailableQuantity())
                .isEqualTo(7);
    }

    @Test
    void shouldRejectOrderWhenStockIsLowerThanQuantityOfProductInCart() {
        Order order = newOrder(new CartItem(mouse, 11));
        when(productService.getProductById(1L))
                .thenReturn(mouse);

        assertThatThrownBy(() -> orderProcessor.processOrder(order))
                .isInstanceOf(OrderProcessingException.class)
                .hasCauseInstanceOf(NoAvailableQuantityException.class);

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.REJECTED);
        assertThat(mouse.getAvailableQuantity())
                .isEqualTo(10);


    }

    @Test
    void shouldSumQuantitiesOfTheSameProductInCart() {
        Order order = newOrder(new CartItem(mouse, 6), new CartItem(mouse, 5));
        when(productService.getProductById(1L))
                .thenReturn(mouse);

        assertThatThrownBy(() -> orderProcessor.processOrder(order))
                .isInstanceOf(OrderProcessingException.class)
                .hasCauseInstanceOf(NoAvailableQuantityException.class);

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.REJECTED);
        assertThat(mouse.getAvailableQuantity())
                .isEqualTo(10);
    }

    @Test
    void shouldNotDecreaseAnyStockWhenOneOfTheProductIsUnavailable() {
        Order order = newOrder(new CartItem(mouse, 3), new CartItem(keyboard, 2));
        when(productService.getProductById(1L))
                .thenReturn(mouse);
        when(productService.getProductById(2L))
                .thenReturn(keyboard);

        assertThatThrownBy(() -> orderProcessor.processOrder(order))
                .isInstanceOf(OrderProcessingException.class);

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.REJECTED);
        assertThat(mouse.getAvailableQuantity())
                .isEqualTo(10);
        assertThat(keyboard.getAvailableQuantity())
                .isEqualTo(1);
    }

    @Test
    void shouldRejectOrderAndRethrowUnexpectedExceptionWithoutWrapping() {
        Order order = newOrder(new CartItem(mouse, 1));
        IllegalArgumentException bug = new IllegalArgumentException("invoice generator failure");
        when(invoiceGenerator.generate(order))
                .thenThrow(bug);

        assertThatThrownBy(() -> orderProcessor.processOrder(order))
                .isSameAs(bug);

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.REJECTED);
    }

    @Test
    void shouldNotProcessTheSameOrderTwice() {
        Order order = newOrder(new CartItem(mouse, 3));
        when(productService.getProductById(1L))
                .thenReturn(mouse);
        orderProcessor.processOrder(order);

        assertThatThrownBy(() -> orderProcessor.processOrder(order))
                .isInstanceOf(InvalidOrderStateException.class);

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.COMPLETED);
        assertThat(mouse.getAvailableQuantity())
                .isEqualTo(7);
        verify(invoiceGenerator, times(1)).generate(order);
    }

    private Order newOrder(CartItem... items) {
        Order order = new Order(customer, List.of(items), BigDecimal.valueOf(100));
        order.assignId(1L);
        return order;
    }

}
