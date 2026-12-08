package exception;

public class NoAvailableQuantityException extends RuntimeException {
    public NoAvailableQuantityException(String productName, int availableQuantity, int requested) {
        super(productName + " - available quantity: " + availableQuantity + ". Requested: " + requested);
    }
}
