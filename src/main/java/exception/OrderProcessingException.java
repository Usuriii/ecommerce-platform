package exception;

public class OrderProcessingException extends ShopException {
    public OrderProcessingException(Long id, ShopException cause) {
        super("Order with ID: " + id + " was rejected: " + cause.getMessage(), cause);
    }
}
