package exception;

public class InvalidPromoCodeException extends ShopException {
    public InvalidPromoCodeException(String promoCode) {
        super("Promo code " + promoCode + " is invalid");
    }
}
