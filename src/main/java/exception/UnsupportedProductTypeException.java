package exception;

public class UnsupportedProductTypeException extends ShopException {
    public UnsupportedProductTypeException() {
        super("Unsupported product type");
    }
}
