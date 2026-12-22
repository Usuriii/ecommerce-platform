package cli;

import exception.ShopException;
import lombok.RequiredArgsConstructor;
import model.*;
import model.enums.*;
import service.CartService;
import service.OrderProcessor;
import service.ProductService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;

/**
 * Text interface of the shop. It shows the menu, reads the user's choices from the console.
 */
@RequiredArgsConstructor
public class CommandLineInterface {
    private final ProductService productService;
    private final CartService cartService;
    private final OrderProcessor orderProcessor;
    private final Scanner scanner = new Scanner(System.in);
    private boolean running = true;

    /**
     * Starts the program: shows the menu and handles the user's choices until the user selects exit.
     */
    public void start() {
        System.out.println("Welcome! Choose option");
        while (running) {
            displayMenu();
            System.out.println();
            options(scanner.nextLine().trim());
        }
    }

    /**
     * Prints the menu options.
     */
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

    /**
     * Runs the action for the chosen menu number. Errors are printed to the user instead of stopping the program.
     * Choosing 0 closes the order processor thread pool and ends the program.
     *
     * @param choice the menu number entered by the user.
     */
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

    /**
     * Prints all products.
     */
    private void displayProducts() {
        productService.getAllProducts().forEach(
                product -> {
                    System.out.println("[ID " + product.getId() + "] " + product);
                    System.out.println("Summary price: " + product.finalPrice() + " PLN");
                }
        );
    }

    /**
     * Asks for the product ID and the quantity and adds the product to the cart.
     * Computers and smartphones can be customized first.
     */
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
        cartService.add(product, askForQuantity());
        System.out.println("Product added to cart");
    }

    /**
     * Prints the items in the cart.
     */
    private void displayCart() {
        if (cartService.getCartItems().isEmpty()) {
            System.out.println("Cart is empty");
            return;
        }
        cartService.getCartItems().forEach(cartItem ->
                System.out.println(cartItem.getProduct().getName() + " - quantity: " + cartItem.getQuantity() +
                        " - summary price: " + cartItem.summaryPrice() + " PLN"));

        BigDecimal discount = cartService.getDiscount();
        if (discount.signum() > 0) {
            System.out.println("Discount: -" + discount + " PLN");
        }
        System.out.println("Total price: " + cartService.getTotalPrice() + " PLN");
    }

    /**
     * Shows the cart items and removes the one chosen by the user.
     */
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

    /**
     * Removes all products from the cart.
     */
    private void clearCart() {
        cartService.clear();
        System.out.println("Shopping cart cleared");
    }

    /**
     * Places an order from the cart and processes it in the background.
     * The invoice is printed when the processing finishes, or an error message when the order is rejected.
     */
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

    /**
     * Asks the user for the first name, last name, email and address.
     *
     * @return the new customer.
     */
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

    /**
     * Shows the options and returns the one chosen by the user.
     *
     * @param component name of the component shown to the user.
     * @param options   the available options.
     * @param <E>       type of the options.
     * @return the chosen option.
     */
    private <E extends Enum<E>> E configurationChoice(String component, E[] options) {
        System.out.println(component);
        for (int i = 0; i < options.length; i++) {
            System.out.println((i + 1) + ". " + options[i].toString());
        }

        while (true) {
            System.out.println("Enter component number");
            String number = scanner.nextLine().trim();
            try {


                int choice = Integer.parseInt(number);

                if (choice >= 1 && choice <= options.length) {
                    return options[choice - 1];
                } else {
                    System.err.println("Choose number from 1 to " + options.length);
                }
            } catch (NumberFormatException e) {
                System.err.println("Enter a valid number");
            }
        }
    }

    /**
     * Asks for phone accessories one by one until the user enters 0.
     *
     * @return the chosen accessories, the list can be empty.
     */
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
            try {
                int choice = Integer.parseInt(number);

                if (choice == 0) {
                    return accessories;
                }
                if (choice < 0 || choice > options.length) {
                    System.err.println("Choose number from 0 to " + options.length);
                    continue;
                }
                accessories.add(options[choice - 1]);
            } catch (NumberFormatException e) {
                System.err.println("Enter a valid number");
            }
        }
    }

    /**
     * Asks until the user answers yes or no.
     *
     * @param question the question shown to the user.
     * @return true when the answer is yes, false when it is no.
     */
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

    /**
     * Asks for a promo code and applies it to the cart. An empty input is ignored.
     */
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

    /**
     * Asks for the quantity until the user enters a number greater than zero.
     *
     * @return the quantity entered by the user.
     */
    private int askForQuantity() {
        while (true) {
            System.out.println("Enter the quantity:");
            String input = scanner.nextLine().trim();
            try {
                int quantity = Integer.parseInt(input);
                if (quantity > 0) {
                    return quantity;
                } else {
                    System.err.println("Quantity must be greater than zero");
                }
            } catch (NumberFormatException e) {
                System.err.println("Enter a valid number");
            }
        }

    }
}
