package exception;

public class ProductNotFoundException extends ShopException {
    public ProductNotFoundException(Long productId) {
        super("Product with ID " + productId + " not found");
    }
}
