package service;

import model.CartItem;
import model.Customer;
import model.Electronics;
import model.Order;
import model.enums.OrderStatus;
import org.junit.jupiter.api.*;
import repository.ComputerRepository;
import repository.ElectronicsRepository;
import repository.IdGenerator;
import repository.SmartphoneRepository;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;

public class OrderProcessorConcurrencyTestIT {
    private ExecutorService pool;
    private OrderProcessor orderProcessor;
    private Customer customer;
    private InvoiceGenerator invoiceGenerator;
    private ProductService productService;
    private IdGenerator idGenerator;
    private ComputerRepository computerRepository;
    private SmartphoneRepository smartphoneRepository;
    private ElectronicsRepository electronicsRepository;
    private Electronics mouse;
    private final AtomicLong orderIds = new AtomicLong();


    @BeforeEach
    void setUp() {
        pool = Executors.newFixedThreadPool(10);
        customer = new Customer("Jan", "Kowalski", "aaa@o2.pl", "niewiem 12-222");
        invoiceGenerator = new InvoiceGenerator(ZoneId.of("Europe/Warsaw"));
        idGenerator = new IdGenerator();
        computerRepository = new ComputerRepository(idGenerator);
        smartphoneRepository = new SmartphoneRepository(idGenerator);
        electronicsRepository = new ElectronicsRepository(idGenerator);
        productService = ProductService.initialize(computerRepository, smartphoneRepository, electronicsRepository);
        orderProcessor = new OrderProcessor(productService, invoiceGenerator);
        mouse = new Electronics("mouse", BigDecimal.valueOf(100), 2000);
        productService.addProduct(mouse);
    }

    @AfterEach
    void off() {
        pool.shutdownNow();
    }

    @RepeatedTest(20)
    @Timeout(30)
    void shouldDecreaseStockCorrectlyWhenManyOrdersProcessedConcurrently() throws Exception {
        int ordersCount = 2000;
        CountDownLatch start = new CountDownLatch(1);
        List<Order> orders = new ArrayList<>();
        List<Future<String>> futures = new ArrayList<>();

        for (int i = 0; i < ordersCount; i++) {
            Order order = newOrder(new CartItem(mouse, 1));
            orders.add(order);
            futures.add(pool.submit(() -> {
                start.await();
                return orderProcessor.processOrder(order);
            }));
        }

        start.countDown();

        for (Future<String> future : futures) {
            future.get();
        }

        assertThat(mouse.getAvailableQuantity()).isZero();

        assertThat(orders)
                .allMatch(order -> order.getStatus() == OrderStatus.COMPLETED);
    }

    private Order newOrder(CartItem... items) {
        Order order = new Order(customer, List.of(items), BigDecimal.TEN);
        order.assignId(orderIds.incrementAndGet());
        return order;
    }

}
