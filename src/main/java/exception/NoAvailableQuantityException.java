package exception;

public class NoAvailableQuantityException extends ShopException {
    public NoAvailableQuantityException(String productName, int availableQuantity, int requested) {
        super(productName + " - available quantity: " + availableQuantity + ". Requested: " + requested);
    }
}
