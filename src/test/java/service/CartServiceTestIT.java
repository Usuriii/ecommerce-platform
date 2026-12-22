package service;

import exception.EmptyCartException;
import exception.InvalidPromoCodeException;
import exception.NoAvailableQuantityException;
import exception.ProductNotFoundException;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.*;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class CartServiceTestIT {
    private Cart cart;
    private IdGenerator idGenerator;
    private ProductService productService;
    private ComputerRepository computerRepository;
    private SmartphoneRepository smartphoneRepository;
    private ElectronicsRepository electronicsRepository;
    private OrderRepository orderRepository;
    private CartService service;
    private Product product;
    private Customer customer;

    @BeforeEach
    void setUp() {
        cart = new Cart();
        idGenerator = new IdGenerator();
        computerRepository = new ComputerRepository(idGenerator);
        smartphoneRepository = new SmartphoneRepository(idGenerator);
        electronicsRepository = new ElectronicsRepository(idGenerator);
        productService = ProductService.initialize(computerRepository, smartphoneRepository, electronicsRepository);
        orderRepository = new OrderRepository();
        service = new CartService(cart, productService, orderRepository);
        product = new Electronics("Mouse", BigDecimal.valueOf(100), 5);
        customer = new Customer("Jan", "Kowalski", "jankow@o2.pl", "ul.Gdzies 1, 00-000");

        productService.addProduct(product);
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
        unknowProduct.assignId(99L);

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
        assertThatThrownBy(() -> service.placeOrder(customer))
                .isInstanceOf(EmptyCartException.class);
    }

    @Test
    void shouldThrowExceptionWhenPlacingOrderWithEmptyCart() {
        assertThatThrownBy(() -> service.placeOrder(customer))
                .isInstanceOf(EmptyCartException.class);

        assertThat(orderRepository.findAll())
                .isEmpty();
    }

    @Test
    void shouldThrowExceptionAndKeepCartWhenCustomerIsNull() {
        service.add(product, 2);

        assertThatThrownBy(() -> service.placeOrder(null))
                .isInstanceOf(NullPointerException.class);

        assertThat(service.getCartItems())
                .hasSize(1);

        assertThat(orderRepository.findAll())
                .isEmpty();
    }

    @Test
    void shouldCreateOrderAndClearCartWhenOrderIsPlaced() {
        service.add(product, 3);

        Order order = service.placeOrder(customer);

        assertThat(order.getItems())
                .hasSize(1);

        assertThat(order.getItems().get(0).getQuantity())
                .isEqualTo(3);

        assertThat(service.getCartItems())
                .isEmpty();
    }

    @Test
    void shouldSaveOrderInRepositoryWithAssignedId() {
        service.add(product, 3);

        Order order = service.placeOrder(customer);

        assertThat(order.getId())
                .isNotNull();

        assertThat(orderRepository.findById(order.getId()))
                .contains(order);
    }

    @Test
    void shouldSumTotalPriceForSeveralProducts() {
        Product keyboard = new Electronics("Keyboard", BigDecimal.valueOf(500), 4);
        productService.addProduct(keyboard);
        service.add(product, 2);
        service.add(keyboard, 1);

        Order order = service.placeOrder(customer);

        assertThat(order.getItems())
                .hasSize(2);

        assertThat(order.getTotalPrice())
                .isEqualByComparingTo("700");
    }

    @Test
    void shouldApplyTenPercentDiscountForXmasCode() {
        service.add(product, 1);
        service.applyPromoCode("XMAS");
        Order order = service.placeOrder(customer);

        assertThat(order.getTotalPrice())
                .isEqualByComparingTo(BigDecimal.valueOf(90));
    }

    @Test
    void shouldResetDiscountAfterPlacingOrder() {
        service.add(product, 1);
        service.applyPromoCode("XMAS");
        service.placeOrder(customer);

        service.add(product, 1);
        Order secondOrder = service.placeOrder(customer);

        assertThat(secondOrder.getTotalPrice())
                .isEqualByComparingTo(BigDecimal.valueOf(100));
    }

    @Test
    void shouldReturnZeroDiscountWhenNoPromoCodeIsApplied() {
        service.add(product, 2);

        assertThat(service.getDiscount())
                .isEqualByComparingTo("0");
    }

    @Test
    void shouldReturnTenPercentOfCartTotalAsDiscountWhenXmasCodeIsApplied() {
        service.add(product, 2);
        service.applyPromoCode("XMAS");

        assertThat(service.getDiscount())
                .isEqualByComparingTo("20");
        assertThat(service.getTotalPrice())
                .isEqualByComparingTo("180");
    }

    @Test
    void shouldClearCartAndResetDiscount() {
        service.add(product, 1);
        service.applyPromoCode("XMAS");

        service.clear();

        assertThat(service.getCartItems())
                .isEmpty();
        service.add(product, 1);
        assertThat(service.getDiscount())
                .isEqualByComparingTo("0");
        assertThat(service.getTotalPrice())
                .isEqualByComparingTo("100");
    }

    @Test
    void shouldIgnoreCaseAndSpacesInPromoCode() {
        service.add(product, 1);

        service.applyPromoCode(" xmas ");

        assertThat(service.getTotalPrice())
                .isEqualByComparingTo("90");
    }

    @Test
    void shouldThrowExceptionWhenPromoCodeIsInvalid() {
        assertThatThrownBy(() -> service.applyPromoCode("WRONG"))
                .isInstanceOf(InvalidPromoCodeException.class);
    }

    @Test
    void shouldKeepDiscountWhenInvalidPromoCodeIsApplied() {
        service.add(product, 1);
        service.applyPromoCode("XMAS");

        assertThatThrownBy(() -> service.applyPromoCode("WRONG"))
                .isInstanceOf(InvalidPromoCodeException.class);

        assertThat(service.getTotalPrice())
                .isEqualByComparingTo("90");
    }

    @Test
    void shouldThrowExceptionWhenPromoCodeIsNull() {
        assertThatThrownBy(() -> service.applyPromoCode(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldReturnAllItemsFromCart() {
        Product keyboard = new Electronics("Keyboard", BigDecimal.valueOf(200), 5);
        productService.addProduct(keyboard);
        service.add(product, 2);
        service.add(keyboard, 1);

        assertThat(service.getCartItems())
                .extracting(CartItem::getProduct)
                .containsExactly(product, keyboard);
    }


}
