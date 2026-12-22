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
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Processes orders: generates the invoice, takes products from stock and sets order status.
 * Only one instance should exist, because two instances would not be thread-safe.
 */
@RequiredArgsConstructor
public class OrderProcessor {
    private final ProductService productService;
    private final InvoiceGenerator invoiceGenerator;
    private final ExecutorService executor = Executors.newFixedThreadPool(4);

    /**
     * Processes the order, generate invoice, checks that all items are in stock, take the stock and marks
     * the order as completed.
     *
     * @param order the order to process.
     * @return the created invoice.
     * @throws NullPointerException if order is null.
     * @throws OrderProcessingException if the order is rejected.
     *
     */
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

    /**
     * Checks that all items are in stock and only then takes them, so a rejected order does not change the stock.
     * It is synchronized so two orders cannot do it at the same time.
     *
     * @param order the order to process
     */
    private synchronized void decreaseOrderItemsStock(Order order) {
        Map<Long, Integer> summaryOrderItemsQuantity = order.getItems().stream()
                .collect(Collectors.groupingBy(
                        item -> item.getProduct().getId(),
                        Collectors.summingInt(CartItem::getQuantity)
                ));

        summaryOrderItemsQuantity.forEach(this::checkAvailable);
        summaryOrderItemsQuantity.forEach((id, quantity) -> findProduct(id).decreaseStock(quantity));
    }

    /**
     * Processes the order in the background and returns a future with the invoice.
     *
     * @param order the order to process
     * @return a future completed with the invoice
     */
    public CompletableFuture<String> processOrderAsync(Order order) {
        return CompletableFuture.supplyAsync(() -> processOrder(order), executor);
    }

    /**
     * Shuts down the thread pool. Waits 30s for running orders to finish then force to shut down.
     * Call it before exiting the application.
     */
    public void close() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
