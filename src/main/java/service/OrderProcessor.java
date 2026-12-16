package service;

import exception.NoAvailableQuantityException;
import exception.OrderProcessingException;
import exception.ShopException;
import lombok.RequiredArgsConstructor;
import model.CartItem;
import model.Order;
import model.Product;

import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class OrderProcessor {
    private final ProductService productService;
    private final InvoiceGenerator invoiceGenerator;

    public String processOrder(Order order) {
        Objects.requireNonNull(order, "Order cannot be null");

        order.markAsProcessing();

        try {
            String generatedInvoice = invoiceGenerator.generate(order);
            decreaseOrderItemsStock(order);
            order.markAsCompleted();
            return generatedInvoice;
        } catch (ShopException e) {
            order.markAsRejected();
            throw new OrderProcessingException(order.getId(), e);
        } catch (RuntimeException e) {
            order.markAsRejected();
            throw e;
        }
    }

    private Product findProduct(Long productId) {
        return productService.getProductById(productId);
    }

    private void checkAvailable(Long productId, int requestedQuantity) {
        Product product = findProduct(productId);
        if (requestedQuantity > product.getAvailableQuantity()) {
            throw new NoAvailableQuantityException(product.getName(), product.getAvailableQuantity(), requestedQuantity);
        }
    }

    private void decreaseOrderItemsStock(Order order) {
        Map<Long, Integer> summaryOrderItemsQuantity = order.getItems().stream()
                .collect(Collectors.groupingBy(
                        item -> item.getProduct().getId(),
                        Collectors.summingInt(CartItem::getQuantity)
                ));

        summaryOrderItemsQuantity.forEach(this::checkAvailable);
        summaryOrderItemsQuantity.forEach((id, quantity) -> findProduct(id).decreaseStock(quantity));
    }
}
