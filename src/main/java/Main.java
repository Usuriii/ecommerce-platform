import cli.CommandLineInterface;
import model.*;
import model.enums.*;
import repository.*;
import service.CartService;
import service.InvoiceGenerator;
import service.OrderProcessor;
import service.ProductService;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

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
        Cart cart = new Cart();
        CartService cartService = new CartService(cart, productService, orderRepository);

        Electronics mouse = new Electronics("Mouse", BigDecimal.valueOf(100), 5);
        Computer baseComp = new Computer("Basic PC", BigDecimal.valueOf(3000), 10, ComputerProcessor.INTEL_CORE_I3,
                Ram.GB_8, GraphicsCard.NVIDIA_RTX_4060, ComputerStorage.HDD_512GB);
        Smartphone baseSmartphone = new Smartphone("Iphone", BigDecimal.valueOf(4000), 12, PhoneColor.BLACK,
                PhoneStorage.GB_64, List.of());

        productService.addProduct(mouse);
        productService.addProduct(baseComp);
        productService.addProduct(baseSmartphone);

        CommandLineInterface cli = new CommandLineInterface(productService, cartService, orderProcessor);
        cli.start();
    }
}
