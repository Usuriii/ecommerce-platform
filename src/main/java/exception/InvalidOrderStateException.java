package exception;

import model.enums.OrderStatus;

public class InvalidOrderStateException extends ShopException {
    public InvalidOrderStateException(OrderStatus from, OrderStatus to) {
        super("Order cannot change status from " + from + " to " + to);
    }
}
