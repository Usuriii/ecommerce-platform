import model.*;
import model.enums.ComputerProcessor;
import model.enums.ComputerStorage;
import model.enums.GraphicsCard;
import model.enums.Ram;
import repository.OrderRepository;
import repository.ProductRepository;
import service.CartService;
import service.InvoiceGenerator;
import service.OrderProcessor;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.Collection;

public class Main {
    public static void main(String[] args) {
        Clock clock = Clock.systemDefaultZone();
        ProductRepository productRepository = new ProductRepository();
        InvoiceGenerator invoiceGenerator = new InvoiceGenerator(clock);
        OrderProcessor orderProcessor = new OrderProcessor(productRepository, invoiceGenerator);
        OrderRepository orderRepository = new OrderRepository();
        Customer customer = new Customer("Jan", "Kowalski", "kowal@o2.pl", "WWA");
        Cart cart = new Cart();
        CartService cartService = new CartService(cart, productRepository, orderRepository);
        Electronics mouse = new Electronics("Mouse", BigDecimal.valueOf(100), 5);
        Computer comp = new Computer("Gaming PC", BigDecimal.valueOf(4000), 10, ComputerProcessor.INTEL_CORE_I3,
                Ram.GB_8, GraphicsCard.NVIDIA_RTX_4060, ComputerStorage.HDD_512GB);
        productRepository.add(mouse);
        productRepository.add(comp);
        Computer configureComp = comp.withConfiguration(ComputerProcessor.AMD_RYZEN_7, Ram.GB_64, GraphicsCard.NVIDIA_RTX_5070, ComputerStorage.SSD_1TB);
        cartService.add(mouse, 2);
        cartService.add(comp, 2);
        cartService.add(configureComp, 2);
        Order order = new Order(customer, cart.getItems(), cart.getTotalPrice());
        orderRepository.add(order);
        Collection<Order> all = orderRepository.findAll();
        all.forEach(System.out::println);
        String invoice = orderProcessor.processOrder(order);
        System.out.println(invoice);
        all.forEach(System.out::println);
        System.out.println(comp.getAvailableQuantity());
    }
}
