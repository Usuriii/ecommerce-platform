package exception;

public class IdAlreadyAssignedException extends ShopException {
    public IdAlreadyAssignedException(String name, Long id) {
        super(name + " already has ID: " + id);
    }
}
