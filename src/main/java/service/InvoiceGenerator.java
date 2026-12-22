package service;

import lombok.RequiredArgsConstructor;
import model.CartItem;
import model.Customer;
import model.Order;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

/**
 * Generates the text of the invoice for an order: seller, buyer, items, discount (if any) and total price.
 * Dates are shown in the time zone given in the constructor.
 */
@RequiredArgsConstructor
public class InvoiceGenerator {

    private static final String LINE = "-".repeat(60);
    private static final String ITEM_FORMAT = "%-24.24s %5d %14s %14s%n";
    private static final String HEADER_FORMAT = "%-24s %5s %14s %14s%n";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private final ZoneId zoneId;

    public String generate(Order order) {
        Objects.requireNonNull(order, "Order cannot be null");

        if (order.getId() == null) {
            throw new IllegalArgumentException("Order must be saved (have an ID) before an invoice is generated");
        }

        Instant createdAt = order.getCreatedAt();
        Customer customer = order.getCustomer();
        StringBuilder invoice = new StringBuilder();

        invoice.append("INVOICE FV/").append(order.getId()).append('/').append(createdAt.atZone(zoneId).getYear()).append('\n');
        invoice.append("Issue date: ").append(DATE_FORMAT.withZone(zoneId).format(createdAt)).append("\n\n");

        invoice.append("SELLER:\n");
        invoice.append("Electronics shop.\n");
        invoice.append("10 Somewhere, Warsaw, Poland\n\n");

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

        BigDecimal subtotal = order.getItems().stream()
                .map(CartItem::summaryPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal discount = subtotal.subtract(order.getTotalPrice());
        if (discount.signum() > 0) {
            invoice.append("Discount: -").append(money(discount)).append(" PLN\n");
        }

        invoice.append("TOTAL: ").append(money(order.getTotalPrice())).append(" PLN\n");

        return invoice.toString();
    }

    private String money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
