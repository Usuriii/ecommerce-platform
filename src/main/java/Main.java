import model.*;
import model.enums.ComputerProcessor;
import model.enums.ComputerStorage;
import model.enums.GraphicsCard;
import model.enums.Ram;
import repository.*;
import service.CartService;
import service.InvoiceGenerator;
import service.OrderProcessor;
import service.ProductService;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.Collection;

public class Main {
    public static void main(String[] args) {
        Clock clock = Clock.systemDefaultZone();

        IdGenerator idGenerator = new IdGenerator();
        ComputerRepository computerRepository = new ComputerRepository(idGenerator);
        SmartphoneRepository smartphoneRepository = new SmartphoneRepository(idGenerator);
        ElectronicsRepository electronicsRepository = new ElectronicsRepository(idGenerator);
        ProductService productService = ProductService.initialize(computerRepository, smartphoneRepository, electronicsRepository);

        InvoiceGenerator invoiceGenerator = new InvoiceGenerator(clock);
        OrderProcessor orderProcessor = new OrderProcessor(productService, invoiceGenerator);
        OrderRepository orderRepository = new OrderRepository();
        Customer customer = new Customer("Jan", "Kowalski", "kowal@o2.pl", "WWA");
        Cart cart = new Cart();
        CartService cartService = new CartService(cart, productService, orderRepository);

        Electronics mouse = new Electronics("Mouse", BigDecimal.valueOf(100), 5);
        Computer comp = new Computer("Gaming PC", BigDecimal.valueOf(4000), 10, ComputerProcessor.INTEL_CORE_I3,
                Ram.GB_8, GraphicsCard.NVIDIA_RTX_4060, ComputerStorage.HDD_512GB);

        productService.addProduct(mouse);
        productService.addProduct(comp);

        Computer configureComp = comp.withConfiguration(ComputerProcessor.AMD_RYZEN_7, Ram.GB_64, GraphicsCard.NVIDIA_RTX_5070, ComputerStorage.SSD_1TB);

        cartService.add(mouse, 2);
        cartService.add(comp, 2);
        cartService.add(configureComp, 2);

        Order order = cartService.placeOrder(customer);

        Collection<Order> allOrders = orderRepository.findAll();
        allOrders.forEach(System.out::println);
        String invoice = orderProcessor.processOrder(order);
        System.out.println(invoice);
        allOrders.forEach(System.out::println);
        System.out.println(comp.getAvailableQuantity());
    }
}
