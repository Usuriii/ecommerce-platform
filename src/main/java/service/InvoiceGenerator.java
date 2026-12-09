package service;

import lombok.RequiredArgsConstructor;
import model.CartItem;
import model.Customer;
import model.Order;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Locale;

@RequiredArgsConstructor
public class InvoiceGenerator {

    private static final String LINE = "-".repeat(60);
    private static final String ITEM_FORMAT = "%-24.24s %5d %14s %14s%n";
    private static final String HEADER_FORMAT = "%-24s %5s %14s %14s%n";

    private final Clock clock;

    public String generate(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        if (order.getId() == null) {
            throw new IllegalArgumentException("Order must be saved (have an ID) before an invoice is generated");
        }

        LocalDate today = LocalDate.now(clock);
        Customer customer = order.getCustomer();
        StringBuilder invoice = new StringBuilder();

        invoice.append("INVOICE FV/").append(order.getId()).append('/').append(today.getYear()).append('\n');
        invoice.append("Issue date: ").append(today).append("\n\n");

        invoice.append("SELLER:\n");
        invoice.append("Example Electronics Ltd.\n");
        invoice.append("10 Example Street, Warsaw, Poland\n\n");

        invoice.append("BUYER:\n");
        invoice.append(customer.getFirstName()).append(' ').append(customer.getLastName()).append('\n');
        invoice.append(customer.getAddress()).append('\n');
        invoice.append(customer.getEmail()).append("\n\n");

        invoice.append(LINE).append('\n');
        invoice.append(String.format(Locale.ROOT, HEADER_FORMAT, "Product", "Qty", "Unit price", "Total"));
        invoice.append(LINE).append('\n');
        for (CartItem item : order.getItems()) {
            invoice.append(String.format(Locale.ROOT, ITEM_FORMAT,
                    item.getProduct().getName(),
                    item.getQuantity(),
                    money(item.getProduct().finalPrice()),
                    money(item.summaryPrice())));
        }
        invoice.append(LINE).append('\n');

        invoice.append("TOTAL: ").append(money(order.getTotalPrice())).append(" PLN\n");

        return invoice.toString();
    }

    private String money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
