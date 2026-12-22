import cli.CommandLineInterface;
import model.*;
import model.enums.*;
import repository.*;
import service.CartService;
import service.InvoiceGenerator;
import service.OrderProcessor;
import service.ProductService;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        IdGenerator idGenerator = new IdGenerator();
        ComputerRepository computerRepository = new ComputerRepository(idGenerator);
        SmartphoneRepository smartphoneRepository = new SmartphoneRepository(idGenerator);
        ElectronicsRepository electronicsRepository = new ElectronicsRepository(idGenerator);
        ProductService productService = ProductService.initialize(computerRepository, smartphoneRepository, electronicsRepository);
        InvoiceGenerator invoiceGenerator = new InvoiceGenerator(ZoneId.of("Europe/Warsaw"));
        OrderProcessor orderProcessor = new OrderProcessor(productService, invoiceGenerator);
        OrderRepository orderRepository = new OrderRepository();
        Cart cart = new Cart();
        CartService cartService = new CartService(cart, productService, orderRepository);

        Electronics mouse = new Electronics("Mouse", BigDecimal.valueOf(100), 5);
        Computer baseComp = new Computer("Basic PC", 10, ComputerProcessor.INTEL_CORE_I3,
                Ram.GB_8, GraphicsCard.NVIDIA_RTX_4060, ComputerStorage.HDD_512GB);
        Smartphone baseSmartphone = new Smartphone(PhoneModel.IPHONE_15, 12, PhoneColor.BLACK,
                PhoneStorage.GB_64, List.of());
        Computer computer = new Computer("Gaming PC", 3, ComputerProcessor.AMD_RYZEN_9, Ram.GB_64,
                GraphicsCard.NVIDIA_RTX_5090, ComputerStorage.SSD_4TB);
        Smartphone smartphone = new Smartphone(PhoneModel.IPHONE_18, 3, PhoneColor.GOLD, PhoneStorage.GB_256,
                List.of(PhoneAccessory.POWERBANK_10000MAH, PhoneAccessory.CHARGER_45W, PhoneAccessory.TEMPERED_GLASS));

        productService.addProduct(mouse);
        productService.addProduct(baseComp);
        productService.addProduct(baseSmartphone);
        productService.addProduct(computer);
        productService.addProduct(smartphone);

        CommandLineInterface cli = new CommandLineInterface(productService, cartService, orderProcessor);
        cli.start();
    }
}
