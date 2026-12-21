package cli;

import exception.ShopException;
import lombok.RequiredArgsConstructor;
import model.*;
import model.enums.*;
import service.CartService;
import service.OrderProcessor;
import service.ProductService;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;

@RequiredArgsConstructor
public class CommandLineInterface {
    private final ProductService productService;
    private final CartService cartService;
    private final OrderProcessor orderProcessor;
    private final Scanner scanner = new Scanner(System.in);
    private boolean running = true;

    public void start() {
        System.out.println("Welcome! Choose option");
        while (running) {
            displayMenu();
            System.out.println();
            options(scanner.nextLine().trim());
        }
    }

    private void displayMenu() {
        System.out.println("""
                \n1. Display products
                2. Add product to cart
                3. View shopping cart
                4. Remove product from cart
                5. Clear shopping cart
                6. Place an order
                7. Apply promo code
                0. Exit
                """
        );
    }

    private void options(String choice) {
        try {
            switch (choice) {
                case "1" -> displayProducts();
                case "2" -> addProductToCart();
                case "3" -> displayCart();
                case "4" -> removeProductFromCart();
                case "5" -> clearCart();
                case "6" -> placeOrder();
                case "7" -> applyPromoCode();
                case "0" -> {
                    orderProcessor.close();
                    System.out.println("Bye!");
                    running = false;
                }
                default -> System.out.println("Wrong number! Choose again");
            }
        } catch (NumberFormatException e) {
            System.err.println(("Enter a valid number"));
        } catch (IllegalArgumentException e) {
            System.err.println((e.getMessage()));
        } catch (ShopException e) {
            System.err.println(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private void displayProducts() {
        productService.getAllProducts().forEach(
                product -> {
                    System.out.println("[ID " + product.getId() + "] " + product);
                    System.out.println("Summary price: " + product.finalPrice() + " PLN");
                }
        );
    }

    private void addProductToCart() {
        System.out.println("Enter product ID:");
        String productId = scanner.nextLine().trim();
        Product product = productService.getProductById(Long.parseLong(productId));

        if (product instanceof Computer computer && askForCustomize("Customize? (yes/no)")) {
            product = computer.withConfiguration(
                    configurationChoice("Processor:", ComputerProcessor.values()),
                    configurationChoice("RAM:", Ram.values()),
                    configurationChoice("Graphic card:", GraphicsCard.values()),
                    configurationChoice("Storage:", ComputerStorage.values())
            );
        } else if (product instanceof Smartphone smartphone && askForCustomize("Customize? (yes/no)")) {
            product = smartphone.withConfiguration(
                    configurationChoice("Color:", PhoneColor.values()),
                    configurationChoice("Storage:", PhoneStorage.values()),
                    chooseAccessories()
            );
        }

        System.out.println("Price: " + product.finalPrice());
        System.out.println("Enter the quantity:");
        String quantity = scanner.nextLine().trim();
        cartService.add(product, Integer.parseInt(quantity));
        System.out.println("Product added to cart");

    }

    private void displayCart() {
        if (cartService.getCartItems().isEmpty()) {
            System.out.println("Cart is empty");
            return;
        }
        cartService.getCartItems().forEach(cartItem ->
                System.out.println(cartItem.getProduct().getName() + " - quantity: " + cartItem.getQuantity() +
                        " - summary price: " + cartItem.summaryPrice() + " PLN"));
        System.out.println("Total price: " + cartService.getTotalPrice() + " PLN");
    }

    private void removeProductFromCart() {
        List<CartItem> cartItems = cartService.getCartItems();
        if (cartItems.isEmpty()) {
            System.out.println("Cart is empty");
            return;
        }
        for (int i = 0; i < cartItems.size(); i++) {
            System.out.println((i + 1) + ". " + cartItems.get(i));
        }
        System.out.println("Enter product number to remove");
        String option = scanner.nextLine().trim();
        int number = Integer.parseInt(option);
        if (number < 1 || number > cartItems.size()) {
            System.out.println("Choose a number from 1 to " + cartItems.size());
            return;
        }
        cartService.remove(cartItems.get(number - 1).getProduct());
    }

    private void clearCart() {
        cartService.clear();
        System.out.println("Shopping cart cleared");
    }

    private void placeOrder() {
        if (cartService.getCartItems().isEmpty()) {
            System.out.println("Cart is empty");
            return;
        }
        Order order = cartService.placeOrder(getCustomerDetails());
        CompletableFuture<String> invoiceFuture = orderProcessor.processOrderAsync(order);
        System.out.println("Order accepted, ID " + order.getId());
        invoiceFuture
                .thenAccept(System.out::println)
                .exceptionally(e -> {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    System.err.println("Order failed: " + cause.getMessage());
                    return null;
                });
    }

    private Customer getCustomerDetails() {
        System.out.println("Enter your first name:");
        String firstName = scanner.nextLine();
        System.out.println("Enter your last name:");
        String lastName = scanner.nextLine();
        System.out.println("Enter your email:");
        String email = scanner.nextLine();
        System.out.println("Enter your address");
        String address = scanner.nextLine();
        return new Customer(firstName, lastName, email, address);
    }

    private <E extends Enum<E>> E configurationChoice(String component, E[] options) {
        System.out.println(component);
        for (int i = 0; i < options.length; i++) {
            System.out.println((i + 1) + ". " + options[i].toString());
        }

        System.out.println("Enter component number");
        String number = scanner.nextLine().trim();
        int choice = Integer.parseInt(number);

        if (choice < 1 || choice > options.length) {
            throw new IllegalArgumentException("Choose number from 1 to " + options.length);
        }

        return options[choice - 1];
    }

    private List<PhoneAccessory> chooseAccessories() {
        PhoneAccessory[] options = PhoneAccessory.values();
        List<PhoneAccessory> accessories = new ArrayList<>();

        while (true) {
            System.out.println("Enter accessory number (0 = end)");
            System.out.println("Accessories: ");
            for (int i = 0; i < options.length; i++) {
                System.out.println((i + 1) + ". " + options[i]);
            }

            String number = scanner.nextLine().trim();
            int choice = Integer.parseInt(number);

            if (choice == 0) {
                return accessories;
            }
            if (choice < 0 || choice > options.length) {
                System.out.println("Choose number from 0 to " + options.length);
                continue;
            }
            accessories.add(options[choice - 1]);
        }
    }

    private boolean askForCustomize(String question) {
        while (true) {
            System.out.println(question);
            String answer = scanner.nextLine().trim();
            if (answer.equalsIgnoreCase("yes")) {
                return true;
            }
            if (answer.equalsIgnoreCase("no")) {
                return false;
            }
            System.out.println("Type yes or no");
        }
    }

    private void applyPromoCode() {
        System.out.println("Enter promo code:");
        String promoCode = scanner.nextLine().trim();
        if (promoCode.isEmpty()) {
            System.err.println("No promo code entered");
            return;
        }
        cartService.applyPromoCode(promoCode);
        System.out.println("Promo code applied. Total price: " + cartService.getTotalPrice() + " PLN");
    }
}
