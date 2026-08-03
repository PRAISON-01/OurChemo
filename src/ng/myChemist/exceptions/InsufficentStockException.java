package ng.myChemist.exceptions;

public class InsufficentStockException extends RuntimeException {
    public InsufficentStockException(String message) {
        super(message);
    }
}
